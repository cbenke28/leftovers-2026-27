package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "shooterTwo", group = "LinearOpmode")
public class shooterTwo extends LinearOpMode {

    private DcMotor shooter1;
    private DcMotor shooter2;
    private Servo pointer;
    private DcMotor transfer;

    double power;
    double target;
    double servot;
    boolean transferOn;

    @Override
    public void runOpMode() {

        shooter1 = hardwareMap.get(DcMotor.class, "shooter1");
        shooter2 = hardwareMap.get(DcMotor.class, "shooter2");
        pointer = hardwareMap.get(Servo.class, "shootangle");
        transfer = hardwareMap.get(DcMotor.class, "transfer");

        shooter1.setDirection(DcMotor.Direction.REVERSE);
        shooter2.setDirection(DcMotor.Direction.FORWARD);
        transfer.setDirection(DcMotor.Direction.REVERSE);

        power = 0.0;

        waitForStart();

        while (opModeIsActive()) {

            if (gamepad1.rightBumperWasPressed()) {power += 0.05;}
            if (gamepad1.leftBumperWasPressed() ) {power -= 0.05;}
            if (power < 0.0) {power = 0.0;}
            if (power > 1.0) {power = 1.0;}

            if (gamepad1.yWasPressed()) {transferOn = !transferOn;}

            if (gamepad1.leftTriggerWasPressed()) {target -= 5;}
            else if (gamepad1.rightTriggerWasPressed()) {target += 5;}

            if (transferOn) {transfer.setPower(1);}
            else {transfer.setPower(0);}

            target = Math.max(0, Math.min(360, target));
            servot = target / 300.0;
            pointer.setPosition(servot);

            shooter1.setPower(power);
            shooter2.setPower(power);

            telemetry.addData("power: ", power);
            telemetry.addData("angle: ", target);
            telemetry.update();

        }
    }
}
