package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name="Mecanum Chassis Drive", group="TeleOp")
public class ChassisDrive extends LinearOpMode {

    private DcMotor frontLeft, frontRight, backLeft, backRight;

    @Override
    public void runOpMode() throws InterruptedException {
        // Hardware mapping (names must match your Robot Configuration)
        frontLeft  = hardwareMap.get(DcMotor.class, "leftFront");
        frontRight = hardwareMap.get(DcMotor.class, "rightFront");
        backLeft   = hardwareMap.get(DcMotor.class, "leftBack");
        backRight  = hardwareMap.get(DcMotor.class, "rightBack");

        // Reverse right side so wheels spin correctly
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Mecanum drive control
            double y = -gamepad1.left_stick_y; // forward/back
            double x = gamepad1.left_stick_x * 1.1; // strafe (scaled to counteract imperfect strafing)
            double rx = -gamepad1.right_stick_x; // rotation

            // Calculate motor powers
            double frontLeftPower  = y + x + rx;
            double backLeftPower   = y - x + rx;
            double frontRightPower = y - x - rx;
            double backRightPower  = y + x - rx;
// Normalize powers if any exceed 1.0
            double max = Math.max(1.0, Math.max(
                Math.abs(frontLeftPower), Math.max(
                Math.abs(backLeftPower), Math.max(
                Math.abs(frontRightPower), Math.abs(backRightPower)))));

            frontLeft.setPower(frontLeftPower / max);
            backLeft.setPower(backLeftPower / max);
            frontRight.setPower(frontRightPower / max);
            backRight.setPower(backRightPower / max);

            telemetry.addData("Front Left", frontLeftPower / max);
            telemetry.addData("Front Right", frontRightPower / max);
            telemetry.addData("Back Left", backLeftPower / max);
            telemetry.addData("Back Right", backRightPower / max);
            telemetry.update();
        }
    }
}
