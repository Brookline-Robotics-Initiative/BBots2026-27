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
import com.turtletracerlib.TurtleTracerReader;
import com.turtletracerlib.auto.TurtleAuto;
import com.turtletracerlib.pathing.NamedCommands;
import com.turtletracerlib.pathing.ProgressTracker;
import java.io.IOException;
import org.firstinspires.ftc.robotcore.external.Telemetry;

@TurtleAuto(name = "shootOneRedGarden")
public class shootOneRedGarden extends SequentialCommandGroup {

  private final Follower follower;
  private final PoseFactory p = PoseFactory.degrees();
  private ProgressTracker tracker;

  // Poses
  private Pose startPoint;
  private Pose DriveToShoot;
  private Pose MoveLeft;
  private Pose Forward;
  private Pose Park;

  // Path chains
  private Path startPointTODriveToShoot;
  private Path DriveToShootTOMoveLeft;
  private Path MoveLeftTOForward;
  private Path ForwardTOPark;

  public shootOneRedGarden(
    final Follower follower,
    HardwareMap hw,
    Telemetry telemetry
  ) throws IOException {
    this.follower = follower;

    TurtleTracerReader pp = new TurtleTracerReader(
      "shootOneRedGarden.turt",
      hw.appContext
    );
    pp.onEvent("OuttakeCommand", NamedCommands.getCommand("OuttakeCommand"))
      .onEvent("IntakeCommand", NamedCommands.getCommand("IntakeCommand"))
      .onEvent("StopIntake", NamedCommands.getCommand("StopIntake"));

    tracker = new ProgressTracker(follower, telemetry);

    // Load poses
    startPoint = pp.get("startPoint");
    DriveToShoot = pp.get("DriveToShoot");
    MoveLeft = pp.get("MoveLeft");
    Forward = pp.get("Forward");
    Park = pp.get("Park");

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
          new WaitCommand(1200),
          new InstantCommand(() -> {
            tracker.registerEvent("StopIntake", 0.600);
            tracker.executeEvent("StopIntake");
          }),
          new WaitCommand(600),
          new InstantCommand(() -> {
            tracker.registerEvent("OuttakeCommand", 0.700);
            tracker.executeEvent("OuttakeCommand");
          }),
          new WaitCommand(1800)
        )
      ),
      new FollowPathCommand(follower, DriveToShootTOMoveLeft),
      new FollowPathCommand(follower, MoveLeftTOForward),
      new InstantCommand(() -> {
        follower.hold(follower.pose().withHeading(0.000));
        follower.algorithm().reset();
      }),
      new WaitUntilCommand(
        () ->
          Math.abs(
            com.pedropathing.utils.Angle.error(follower.pose().heading(), 0.000)
          ) < 0.01
      ),
      new FollowPathCommand(follower, ForwardTOPark)
    );
  }

  public void buildPaths() {
    startPointTODriveToShoot = line(startPoint, DriveToShoot).linear(
      Math.toRadians(90),
      Math.toRadians(90)
    );

    DriveToShootTOMoveLeft = line(DriveToShoot, MoveLeft).linear(
      Math.toRadians(0),
      Math.toRadians(0)
    );

    MoveLeftTOForward = line(MoveLeft, Forward).linear(
      Math.toRadians(0),
      Math.toRadians(0)
    );

    ForwardTOPark = line(Forward, Park).linear(
      Math.toRadians(0),
      Math.toRadians(0)
    );
  }
}
