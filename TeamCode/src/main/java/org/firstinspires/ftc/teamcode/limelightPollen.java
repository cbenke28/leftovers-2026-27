package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "limelightPollen", group = "Autonomous")
public class limelightPollen extends limelightTest {

    // Dedicated pipeline for Pollen tracking (Pipeline 2)
    public static final int POLLEN_PIPELINE = 2;

    @Override
    public void runOpMode() {
        // Initialize Pedro Pathing follower
        follower = Constants.create(hardwareMap);

        // Initialize Limelight camera
        limelight = initLimelight();

        if (limelight == null) {
            while (!isStopRequested() && !opModeIsActive()) {
                telemetry.addData("ERROR", "Limelight3A not found in hardwareMap!");
                telemetry.update();
                sleep(200);
            }
            return;
        }

        // Lock allowed pipelines solely to Pipeline 2 (Pollen)
        setAllowedPipelines(new int[]{ POLLEN_PIPELINE });
        activePipeline = POLLEN_PIPELINE;

        limelight.pipelineSwitch(POLLEN_PIPELINE);
        limelight.start();

        // Pre-start telemetry loop
        while (!isStopRequested() && !opModeIsActive()) {
            TargetData target = extractTarget(limelight.getLatestResult());
            LLStatus status = limelight.getStatus();

            telemetry.addData("Mode", "Pollen Tracker (Pipeline 2)");
            telemetry.addData("FPS", status.getFps());
            telemetry.addData("Target Found", target.found ? target.source : "None (tx=%.1f, ty=%.1f)", target.tx, target.ty);
            telemetry.update();
            sleep(20);
        }

        if (isStopRequested()) {
            limelight.stop();
            return;
        }

        // Main Pollen Locating & Approach Loop
        while (opModeIsActive() && !isStopRequested()) {
            TargetData target = extractTarget(limelight.getLatestResult());

            if (!target.found) {
                telemetry.addData("Status", "Searching for Pollen on Pipeline %d...", POLLEN_PIPELINE);
            } else {
                // Check if robot has reached the pollen target area threshold
                if (target.ta >= PICKUP_AREA_THRESHOLD) {
                    follower.manual(0.0, 0.0, 0.0);
                    follower.update();

                    telemetry.addData("Status", "POLLEN REACHED! (ta: %.2f)", target.ta);
                    telemetry.update();
                } else {
                    telemetry.addData("Status", "Approaching Pollen...");
                    telemetry.addData("Tracking", "Pollen (tx=%.1f, ty=%.1f, ta=%.2f)", target.tx, target.ty, target.ta);
                }
            }

            // Calculate smoothed driving powers toward detected pollen
            double[] control = computeSmoothedControl(target);
            follower.manual(control[0], 0.0, control[1]);
            follower.update();
            telemetry.update();
        }

        // Cleanup: stop camera when finished
        limelight.stop();
    }
}
