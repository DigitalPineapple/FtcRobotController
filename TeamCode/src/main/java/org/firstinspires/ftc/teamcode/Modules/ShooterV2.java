package org.firstinspires.ftc.teamcode.Modules;

import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.NECTAR_GATE_SERVO_CLOSED_POSITION;
import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.NECTAR_GATE_SERVO_OPEN_POSITION;
import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.POLLEN_FLYWHEEL_VELOCITY;
import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.POLLEN_GATE_SERVO_CLOSED_POSITION;
import static org.firstinspires.ftc.teamcode.Modules.RobotConfig.POLLEN_GATE_SERVO_OPEN_POSITION;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class ShooterV2 {
    private DcMotorEx pollenFlywheelMotor;
    private DcMotorEx nectarFlywheelMotor;
    private Servo pollenGateServo;
    private Servo nectarGateServo;
    private double pollenManualVelocity = POLLEN_FLYWHEEL_VELOCITY;
    private double nectarManualVelocity = RobotConfig.NECTAR_FLYWHEEL_VELOCITY;
    private boolean lastGp2LeftTrigger = false;
    private boolean lastGp2LeftBumper = false;
    private boolean lastGp2RightTrigger = false;
    private boolean lastGp2RightBumper = false;
    public ShooterV2(HardwareMap hardwareMap) {
        nectarFlywheelMotor = hardwareMap.get(DcMotorEx.class, "nectarFlywheelMotor");
        pollenFlywheelMotor = hardwareMap.get(DcMotorEx.class, "pollenFlywheelMotor");
        pollenGateServo = hardwareMap.get(Servo.class, "pollenGateServo");
        nectarGateServo = hardwareMap.get(Servo.class, "nectarGateServo");
        nectarFlywheelMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        nectarFlywheelMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        pollenFlywheelMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pollenFlywheelMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        pollenGateServo.setPosition(RobotConfig.POLLEN_GATE_SERVO_CLOSED_POSITION);
        nectarGateServo.setPosition(RobotConfig.NECTAR_GATE_SERVO_CLOSED_POSITION);
        pollenManualVelocity = POLLEN_FLYWHEEL_VELOCITY;
        nectarManualVelocity = RobotConfig.NECTAR_FLYWHEEL_VELOCITY;
    }
    public void shooterFullPower() {
        pollenFlywheelMotor.setVelocity(pollenManualVelocity);
        nectarFlywheelMotor.setVelocity(nectarManualVelocity);
    }
    public void shooterPassivePower() {
        pollenFlywheelMotor.setVelocity(pollenManualVelocity*0.75);
        nectarFlywheelMotor.setVelocity(nectarManualVelocity*0.75);
    }
    public boolean isPollenReady() {
        double requiredThreshold = Math.abs(pollenManualVelocity) * RobotConfig.SHOOTER_FULL_POWER_THRESHOLD;
        return Math.abs(pollenFlywheelMotor.getVelocity()) >= requiredThreshold;
    }

    public boolean isNectarReady() {
        double requiredThreshold = Math.abs(nectarManualVelocity)*RobotConfig.SHOOTER_FULL_POWER_THRESHOLD;
        return Math.abs(nectarFlywheelMotor.getVelocity())>=requiredThreshold;
    }
    public void shootPollen() {
        shooterFullPower();
        if (isPollenReady()) {
            pollenGateServo.setPosition(POLLEN_GATE_SERVO_OPEN_POSITION);
        } else {
            pollenGateServo.setPosition(POLLEN_GATE_SERVO_CLOSED_POSITION);
        }
    }
    public void shootNectar() {
        shooterFullPower();
        if (isNectarReady()) {
            nectarGateServo.setPosition(NECTAR_GATE_SERVO_OPEN_POSITION);
        } else {
            nectarGateServo.setPosition(NECTAR_GATE_SERVO_CLOSED_POSITION);
        }
    }
    public void stopShooting() {
        shooterPassivePower();
        pollenGateServo.setPosition(POLLEN_GATE_SERVO_CLOSED_POSITION);
        nectarGateServo.setPosition(NECTAR_GATE_SERVO_CLOSED_POSITION);
    }
    public void update(Gamepad gp1, Gamepad gp2) {
       boolean currentGp2LeftTrigger = gp2.left_trigger > 0.5;
       boolean currentGp2LeftBumper = gp2.left_bumper;
       boolean currentGp2RightTrigger = gp2.right_trigger > 0.5;
       boolean currentGp2RightBumper = gp2.right_bumper;

       if (currentGp2LeftTrigger && !lastGp2LeftTrigger) {
           if (Math.abs(pollenManualVelocity) > 1500) {
               pollenManualVelocity -= 10.0;
           }
       }
       if (currentGp2LeftBumper && !lastGp2LeftBumper) {
           if (Math.abs(pollenManualVelocity) < 2500) {
               pollenManualVelocity += 10.0;
           }
       }

       if (currentGp2RightTrigger && !lastGp2RightTrigger) {
           if (Math.abs(nectarManualVelocity) > 1500) {
               nectarManualVelocity += 10.0;
           }
       }
       if (currentGp2RightBumper && !lastGp2RightBumper) {
           if (Math.abs(nectarManualVelocity) < 2500) {
               nectarManualVelocity -= 10.0;
           }
       }

       lastGp2LeftTrigger = currentGp2LeftTrigger;
       lastGp2LeftBumper = currentGp2LeftBumper;
       lastGp2RightTrigger = currentGp2RightTrigger;
       lastGp2RightBumper = currentGp2RightBumper;
        if (gp1.x) {
            shootPollen();
        } else if (gp1.b) {
            shootNectar();
        } else {
            stopShooting();
        }
    }

    public void sendTelemetry(Telemetry telemetry){
        telemetry.addData("Pollen Target", Math.abs(pollenManualVelocity));
        telemetry.addData("Nectar Target", Math.abs(nectarManualVelocity));
        telemetry.addData("Pollen Vel", Math.abs(pollenFlywheelMotor.getVelocity()));
        telemetry.addData("Nectar Vel", Math.abs(nectarFlywheelMotor.getVelocity()));
    }
}

