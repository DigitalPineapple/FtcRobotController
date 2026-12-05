package org.firstinspires.ftc.teamcode.Testing;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Turret Shooter Test")
public class TurretShooterTest extends OpMode {

    private DcMotorEx turretShooter;
    private double maxVelocity = 0.0;

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(
                telemetry,
                FtcDashboard.getInstance().getTelemetry());

        turretShooter = hardwareMap.get(
                DcMotorEx.class, "turretShooter");

        turretShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.setMsTransmissionInterval(20);
    }

    @Override
    public void start() {
        turretShooter.setPower(-1.0);
    }

    @Override
    public void loop() {
        double velocity = Math.abs(turretShooter.getVelocity());

        maxVelocity = Math.max(maxVelocity, velocity);

        telemetry.addData("Current Velocity", velocity);
        telemetry.addData("Maximum Velocity", maxVelocity);
        telemetry.update();
    }

    @Override
    public void stop() {
        turretShooter.setPower(0);
    }
}