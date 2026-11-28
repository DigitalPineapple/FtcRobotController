
package org.firstinspires.ftc.teamcode.Auto;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Modules.IntakeV2;
import org.firstinspires.ftc.teamcode.Modules.OpModeStorage;
import org.firstinspires.ftc.teamcode.Modules.ShooterV2;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "NewShootingAutoJan30Qual")
public class NewShootingAutoJan30Qual extends OpMode {

    private Follower follower;
    private IntakeV2 intake;
    private ShooterV2 shooter;

    private final ElapsedTime shootingTimer = new ElapsedTime();
    private final ElapsedTime intakeTimer = new ElapsedTime();

    private static final double SHOOTING_DURATION_SECONDS = 7.0;
    private static final double INTAKE_DURATION_SECONDS = 2.0;
    private static final double POSE_TOLERANCE = 0.75;

    private enum AutoState {
        INITIAL_SHOOT,
        FIRST_ROUTE,
        FIRST_INTAKE,
        ROUTE_TO_SEVENTH,
        SEVENTH_SHOOT,
        ROUTE_TO_FLOWER,
        FLOWER_INTAKE,
        FLOWER_SHOOT,
        ROUTE_TO_PARK,
        DONE
    }

    private AutoState autoState = AutoState.INITIAL_SHOOT;

    private boolean shooterReady = false;
    private boolean parkingStarted = false;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // =========================
    // POSES
    // =========================

    private final Pose firstPose =
            poseFactory.of(23.18, 8.29, 270);

    private final Pose secondPose =
            poseFactory.of(23.15, 46.79, 270);

    private final Pose intakePose =
            poseFactory.of(13.15, 46.79, 180);

    private final Pose fifthPose =
            poseFactory.of(14.71, 106.93, 180);

    private final Pose sixthPose =
            poseFactory.of(58.06, 106.7, 90);

    private final Pose seventhPose =
            poseFactory.of(46.51, 119.2, 270);

    private final Pose flowerIntakePose =
            poseFactory.of(46.6, 129.2, 270);

    private final Pose parkPose =
            poseFactory.of(4.81, 107.16, 270);

    // =========================
    // PATHS
    // =========================

    private Path firstToSecond() {
        return line(firstPose, secondPose)
                .linear(firstPose, secondPose);
    }

    private Path secondToIntake() {
        return line(secondPose, intakePose)
                .linear(secondPose, intakePose);
    }

    private Path intakeToFifth() {
        return line(intakePose, fifthPose)
                .linear(intakePose, fifthPose);
    }

    private Path fifthToSixth() {
        return line(fifthPose, sixthPose)
                .linear(fifthPose, sixthPose);
    }

    private Path sixthToSeventh() {
        return line(sixthPose, seventhPose)
                .linear(sixthPose, seventhPose);
    }

    private Path seventhToFlower() {
        return line(seventhPose, flowerIntakePose)
                .linear(seventhPose, flowerIntakePose);
    }

    private Path flowerToPark() {
        return line(flowerIntakePose, parkPose)
                .linear(flowerIntakePose, parkPose);
    }

    // =========================
    // ROUTES
    // =========================

    private Command firstRoute() {
        return sequential(
                follow(follower, firstToSecond()),
                follow(follower, secondToIntake())
        );
    }

    private Command routeToSeventh() {
        return sequential(
                follow(follower, fifthToSixth()),
                follow(follower, sixthToSeventh())
        );
    }

    private Command routeToFlower() {
        return sequential(
                follow(follower, seventhToFlower())
        );
    }

    private Command routeToPark() {
        return sequential(
                follow(follower, flowerToPark())
        );
    }

    // =========================
    // POSITION CHECK
    // =========================

    private boolean isAtPose(Pose target) {
        double dx = follower.pose().x() - target.x();
        double dy = follower.pose().y() - target.y();

        return Math.hypot(dx, dy) <= POSE_TOLERANCE;
    }

    private boolean pathFinishedAt(Pose target) {
        return !follower.isBusy() && isAtPose(target);
    }

    // =========================
    // SHOOTER
    // =========================

    private void startShooting() {
        shooterReady = false;
        shootingTimer.reset();

        shooter.shootPollen();
    }

    private boolean updateShooting() {

        shooter.shootPollen();

        if (!shooterReady && shooter.isPollenReady()) {
            shooterReady = true;
            shootingTimer.reset();
        }

        if (shooterReady &&
                shootingTimer.seconds() >= SHOOTING_DURATION_SECONDS) {

            shooter.stopShooting();
            return true;
        }

        return false;
    }

    private void stopShooter() {
        if (shooter != null) {
            shooter.stopShooting();
        }
    }

    // =========================
    // INIT
    // =========================

    @Override
    public void init() {

        Scheduler.reset();

        intake = new IntakeV2(hardwareMap);
        shooter = new ShooterV2(hardwareMap);

        intake.moveFlowerUp();
        intake.stopIntake();

        shooter.stopShooting();

        follower = Constants.create(hardwareMap);
        follower.setPose(firstPose);
        follower.update();

        autoState = AutoState.INITIAL_SHOOT;

        telemetry.addLine("Autonomous Initialized");
        telemetry.update();
    }

    // =========================
    // START
    // =========================

    @Override
    public void start() {
        startShooting();
    }

    // =========================
    // MAIN LOOP
    // =========================

    @Override
    public void loop() {

        follower.update();
        Scheduler.execute();

        switch (autoState) {

            // Shoot before moving
            case INITIAL_SHOOT:

                if (updateShooting()) {
                    schedule(firstRoute());
                    autoState = AutoState.FIRST_ROUTE;
                }

                break;

            // Drive to the first intake location
            case FIRST_ROUTE:

                if (pathFinishedAt(intakePose)) {

                    intake.moveFlowerDown();
                    intake.startIntake();

                    schedule(
                            follow(follower, intakeToFifth())
                    );

                    autoState = AutoState.FIRST_INTAKE;
                }

                break;

            // Intake while driving to fifthPose
            case FIRST_INTAKE:

                if (pathFinishedAt(fifthPose)) {

                    intake.stopIntake();
                    intake.moveFlowerUp();

                    schedule(routeToSeventh());

                    autoState = AutoState.ROUTE_TO_SEVENTH;
                }

                break;

            // Drive through sixthPose to seventhPose
            case ROUTE_TO_SEVENTH:

                if (pathFinishedAt(seventhPose)) {

                    startShooting();
                    autoState = AutoState.SEVENTH_SHOOT;
                }

                break;

            // Shoot at seventhPose
            case SEVENTH_SHOOT:

                if (updateShooting()) {

                    schedule(routeToFlower());
                    autoState = AutoState.ROUTE_TO_FLOWER;
                }

                break;

            // Drive to flower intake location
            case ROUTE_TO_FLOWER:

                if (pathFinishedAt(flowerIntakePose)) {

                    intake.moveFlowerDown();
                    intake.startIntake();

                    intakeTimer.reset();

                    autoState = AutoState.FLOWER_INTAKE;
                }

                break;

            // Intake for two seconds
            case FLOWER_INTAKE:

                if (intakeTimer.seconds() >= INTAKE_DURATION_SECONDS) {

                    intake.stopIntake();
                    intake.moveFlowerUp();

                    startShooting();

                    autoState = AutoState.FLOWER_SHOOT;
                }

                break;

            // Shoot after flower intake
            case FLOWER_SHOOT:

                if (updateShooting()) {

                    intake.moveFlowerUp();
                    intake.startIntake();

                    schedule(routeToPark());

                    autoState = AutoState.ROUTE_TO_PARK;
                }

                break;

            // Keep intake running while driving to park
            case ROUTE_TO_PARK:

                if (pathFinishedAt(parkPose)) {

                    intake.stopIntake();

                    parkingStarted = true;
                    autoState = AutoState.DONE;
                }

                break;

            // Finished
            case DONE:

                intake.stopIntake();
                stopShooter();

                break;
        }

        // =========================
        // TELEMETRY
        // =========================

        telemetry.addData("Auto State", autoState);
        telemetry.addData("Shooter Ready", shooterReady);

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());

        telemetry.addData(
                "Heading",
                Math.toDegrees(follower.pose().heading())
        );

        telemetry.addData("Follower Busy", follower.isBusy());
        telemetry.addData("Parking Started", parkingStarted);

        shooter.sendTelemetry(telemetry);

        telemetry.update();
    }

    // =========================
    // STOP
    // =========================

    @Override
    public void stop() {

        stopShooter();

        if (intake != null) {
            intake.stopIntake();
            intake.moveFlowerUp();
        }

        Scheduler.reset();

        if (follower != null) {
            OpModeStorage.autonomousEndPose = follower.pose();
        }
    }
}
