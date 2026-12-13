/* ============================================================= *
 *                 Turtle Tracer — Auto-Generated                *
 *                                                               *
 *  Version: 2.7.1.                                              *
 *  Copyright (c) 2026 Matthew Allen                             *
 *                                                               *
 *  THIS FILE IS AUTO-GENERATED — DO NOT EDIT MANUALLY.          *
 *  Changes will be overwritten when regenerated.                *
 * ============================================================= */

package org.firstinspires.ftc.teamcode.Commands.AutoCommands;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.api.Paths.path;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelRaceGroup;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;
import com.turtletracerlib.auto.TurtleAuto;
import com.turtletracerlib.pathing.NamedCommands;
import com.turtletracerlib.pathing.ProgressTracker;
import java.io.IOException;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@TurtleAuto(name = "shootTwoBlueGarden")
public class shootTwoBlueGarden extends SequentialCommandGroup {

  private final Follower follower;
  private final PoseFactory p = PoseFactory.degrees();
  private ProgressTracker tracker;

  // Poses
  private Pose startPoint;
  private Pose DriveToShoot;
  private Pose Left;
  private Pose Forward;
  private Pose Park;

  // Path chains
  private Path startPointTODriveToShoot;
  private Path DriveToShootTOLeft;
  private Path LeftTOForward;
  private Path ForwardTOPark;

  public shootTwoBlueGarden(
    final Follower follower,
    HardwareMap hw,
    Telemetry telemetry
  ) throws IOException {
    this.follower = follower;

    tracker = new ProgressTracker(follower, telemetry);

    // Load poses
    startPoint = p.of(87.396, 134.026, -90);
    DriveToShoot = p.of(87.396, 126.444, -90);
    Left = p.of(112.341, 126.444, -90);
    Forward = p.of(112.341, 45.823, -90);
    Park = p.of(128.522, 45.823, 180);

    follower.setPose(startPoint);

    buildPaths();

    addCommands(
      new FollowPathCommand(follower, startPointTODriveToShoot),
      new ParallelRaceGroup(
        new WaitCommand(6000),
        new SequentialCommandGroup(
          new WaitCommand(300),
          new InstantCommand(() -> {
            tracker.registerEvent("OuttakeCommand", 0.050);
            tracker.executeEvent("OuttakeCommand");
          }),
          new WaitCommand(2100),
          new InstantCommand(() -> {
            tracker.registerEvent("IntakeCommand", 0.400);
            tracker.executeEvent("IntakeCommand");
          }),
          new WaitCommand(240),
          new InstantCommand(() -> {
            tracker.registerEvent("StopIntake", 0.440);
            tracker.executeEvent("StopIntake");
          }),
          new WaitCommand(1560),
          new InstantCommand(() -> {
            tracker.registerEvent("OuttakeCommand", 0.700);
            tracker.executeEvent("OuttakeCommand");
          }),
          new WaitCommand(1800)
        )
      ),
      new FollowPathCommand(follower, DriveToShootTOLeft),
      new FollowPathCommand(follower, LeftTOForward),
      new InstantCommand(() -> {
        follower.hold(follower.pose().withHeading(3.142));
        follower.algorithm().reset();
      }),
      new WaitUntilCommand(
        () ->
          Math.abs(
            com.pedropathing.utils.Angle.error(follower.pose().heading(), 3.142)
          ) < 0.01
      ),
      new FollowPathCommand(follower, ForwardTOPark)
    );
  }

  public void buildPaths() {
    // Max speeds are set through Constants.foresightConfig (Pedro's "Modifying Constants").
    // If the build fails with "cannot find symbol ... foresightConfig", your Constants class needs a public static ForesightConfig foresightConfig that your Follower is built from.
    startPointTODriveToShoot = line(startPoint, DriveToShoot)
      .linear(Math.toRadians(-90), Math.toRadians(-90))
      .with(Constants.foresightConfig.maxVelocityConstraint.at(40.0));

    DriveToShootTOLeft = line(DriveToShoot, Left).linear(
      Math.toRadians(-90),
      Math.toRadians(-90)
    );

    LeftTOForward = line(Left, Forward).linear(
      Math.toRadians(-90),
      Math.toRadians(-90)
    );

    ForwardTOPark = line(Forward, Park).linear(
      Math.toRadians(180),
      Math.toRadians(180)
    );
  }
}
