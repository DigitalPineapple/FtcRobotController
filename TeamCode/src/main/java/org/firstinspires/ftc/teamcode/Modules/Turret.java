package org.firstinspires.ftc.teamcode.Modules;

import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.*;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class Turret {

    private ServoImplEx turretServo;

    public Turret(HardwareMap hardwareMap) {
        turretServo = hardwareMap.get(
                ServoImplEx.class, "turretServo");

        turretServo.setPwmRange(
                new PwmControl.PwmRange(500, 2500));
    }

    public void setAngle(double angleDeg) {
        double position = TURRET_CENTER_POS
                - (angleDeg * TURRET_GEAR_RATIO)
                / TURRET_SERVO_RANGE_DEG;

        turretServo.setPosition(Range.clip(
                position,
                TURRET_MIN_POS,
                TURRET_MAX_POS));
    }

    public void aimAtGoal(Pose robotPose) {
        double dx = GOAL_X - robotPose.x();
        double dy = GOAL_Y - robotPose.y();

        double targetHeading = Math.atan2(dy, dx);

        double relativeAngle = AngleUnit.normalizeRadians(
                targetHeading - robotPose.heading());

        setAngle(Math.toDegrees(relativeAngle));
    }

    public double getPosition() {
        return turretServo.getPosition();
    }
}