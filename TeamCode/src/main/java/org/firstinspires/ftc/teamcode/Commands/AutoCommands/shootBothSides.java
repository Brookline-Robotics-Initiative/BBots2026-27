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
import java.io.IOException;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class shootBothSides extends SequentialCommandGroup {

  private final Follower follower;
  private final PoseFactory p = PoseFactory.degrees();

  // Poses
  private Pose startPoint;
  private Pose ShootPosition;
  private Pose Garden;
  private Pose Garden_line1_control1;
  private Pose ShootPosition_line2_control1;

  // Path chains
  private Path startPointTOShootPosition;
  private Path ShootPositionTOGarden;
  private Path GardenTOShootPosition;

  public shootBothSides(
    final Follower follower,
    HardwareMap hw,
    Telemetry telemetry
  ) throws IOException {
    this.follower = follower;

    // Load poses
    startPoint = p.of(54.915, 13.762, 90);
    ShootPosition = p.of(60.000, 25.313, 90);
    Garden = p.of(14.494, 11.906, -90);
    Garden_line1_control1 = p.of(15.650, 54.080, 0.0);
    ShootPosition_line2_control1 = p.of(36.855, 9.602, 0.0);

    follower.setPose(startPoint);

    buildPaths();

    addCommands(
      new FollowPathCommand(follower, startPointTOShootPosition),
      new WaitCommand(2000),
      new FollowPathCommand(follower, ShootPositionTOGarden),
      new WaitCommand(2000),
      new FollowPathCommand(follower, GardenTOShootPosition)
    );
  }

  public void buildPaths() {
    startPointTOShootPosition = line(startPoint, ShootPosition).linear(
      Math.toRadians(90),
      Math.toRadians(90)
    );

    ShootPositionTOGarden = curve(
      ShootPosition,
      p.of(15.650, 54.080, 0.0),
      Garden
    ).heading(
      Interpolator.longLinear(Math.toRadians(-89), Math.toRadians(-90))
    );

    GardenTOShootPosition = curve(
      Garden,
      p.of(36.855, 9.602, 0.0),
      ShootPosition
    ).linear(Math.toRadians(90), Math.toRadians(90));
  }
}
