package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;


@Autonomous(name = "Basic AutoOp", group = "AutoOp")
public class AutoOp extends LinearOpMode {

    DcMotor leftFront, rightFront, leftBack, rightBack;

    GoBildaPinpointDriver pinpoint;

    @Override
    public void runOpMode() throws InterruptedException {
        // Motor setup
        defineHardware();

        waitForStart();

        for(int i = 1; i < 6; i++) {
            double power = 0.5;
            moveForward(power, 1000);
            turnToHeading(power, i * 90, 0.5);
            if (i == 5) {
                i = 1;
            }
        }
    }

    private void defineHardware() {
        leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        leftBack = hardwareMap.get(DcMotor.class, "leftBack");
        rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        rightBack = hardwareMap.get(DcMotor.class, "rightBack");

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        leftFront.setDirection(DcMotor.Direction.FORWARD);
        leftBack.setDirection(DcMotor.Direction.FORWARD);
        rightFront.setDirection(DcMotor.Direction.REVERSE);
        rightBack.setDirection(DcMotor.Direction.REVERSE);

        configurePinpoint();
    }

    public void moveForward(double power, long time) {
        leftFront.setPower(power);
        rightFront.setPower(power);
        leftBack.setPower(power);
        rightBack.setPower(power);
        sleep(time);
        stopMotors();
    }

    public void turnToHeading(double power, double targetAngle, double tolerance) {

        telemetry.addLine("turning has started");
        telemetry.addLine("power: " + power + ", target angle: " + targetAngle + ", tolerance: " + tolerance);
        telemetry.update();

        while (opModeIsActive()) {
            pinpoint.update();
            double currentHeading = pinpoint.getPosition().getHeading(AngleUnit.DEGREES);
            double error = normalizeAngle(targetAngle - currentHeading);

            telemetry.addData("The current heading", currentHeading);
            telemetry.addData("the target heading", targetAngle);
            telemetry.addData("error", error);
            telemetry.update();

            if (Math.abs(error) <= tolerance) break;

            double turnDirection = Math.signum(error);
            setRotationalPower(turnDirection * power);
        }

        stopMotors();
    }

    private void setRotationalPower(double power) {
        leftFront.setPower(power);
        rightFront.setPower(-power);
        leftBack.setPower(power);
        rightBack.setPower(-power);
    }
    private void stopMotors() {
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftBack.setPower(0);
        rightBack.setPower(0);
    }

    public double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }

    public void configurePinpoint(){
        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
        pinpoint.resetPosAndIMU();
    }

}
