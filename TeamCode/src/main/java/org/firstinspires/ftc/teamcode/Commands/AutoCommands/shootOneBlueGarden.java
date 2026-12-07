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

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelRaceGroup;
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

@TurtleAuto(name = "shootOneBlueGarden")
public class shootOneBlueGarden extends SequentialCommandGroup {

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

  public shootOneBlueGarden(final Follower follower, HardwareMap hw, Telemetry telemetry)
      throws IOException {
    this.follower = follower;

    TurtleTracerReader pp = new TurtleTracerReader("shootOneBlueGarden.turt", hw.appContext);
    pp.onEvent("OuttakeCommand", NamedCommands.getCommand("OuttakeCommand"))
        .onEvent("StopOuttake", NamedCommands.getCommand("StopOuttake"));

    tracker = new ProgressTracker(follower, telemetry);

    // Load poses
    startPoint = pp.get("startPoint");
    DriveToShoot = pp.get("DriveToShoot");
    Left = pp.get("Left");
    Forward = pp.get("Forward");
    Park = pp.get("Park");

    follower.setPose(startPoint);

    buildPaths();

    addCommands(
        new FollowPathCommand(follower, startPointTODriveToShoot),
        new ParallelRaceGroup(
            new WaitCommand(2000),
            new SequentialCommandGroup(
                new WaitCommand(40),
                new InstantCommand(
                    () -> {
                      tracker.registerEvent("OuttakeCommand", 0.020);
                      tracker.executeEvent("OuttakeCommand");
                    }),
                new WaitCommand(960),
                new InstantCommand(
                    () -> {
                      tracker.registerEvent("StopOuttake", 0.500);
                      tracker.executeEvent("StopOuttake");
                    }),
                new WaitCommand(1000))),
        new FollowPathCommand(follower, DriveToShootTOLeft),
        new FollowPathCommand(follower, LeftTOForward),
        new InstantCommand(
            () -> {
              follower.hold(follower.pose().withHeading(3.142));
              follower.algorithm().reset();
            }),
        new WaitUntilCommand(
            () ->
                Math.abs(com.pedropathing.utils.Angle.error(follower.pose().heading(), 3.142))
                    < 0.01),
        new FollowPathCommand(follower, ForwardTOPark));
  }

  public void buildPaths() {
    startPointTODriveToShoot =
        line(startPoint, DriveToShoot).linear(Math.toRadians(-90), Math.toRadians(-90));

    DriveToShootTOLeft = line(DriveToShoot, Left).linear(Math.toRadians(-90), Math.toRadians(-90));

    LeftTOForward = line(Left, Forward).linear(Math.toRadians(-90), Math.toRadians(-90));

    ForwardTOPark = line(Forward, Park).linear(Math.toRadians(180), Math.toRadians(180));
  }
}
