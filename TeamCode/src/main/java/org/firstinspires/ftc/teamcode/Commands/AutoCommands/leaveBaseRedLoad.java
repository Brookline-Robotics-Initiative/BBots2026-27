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

public class leaveBaseRedLoad extends SequentialCommandGroup {

  private final Follower follower;
  private final PoseFactory p = PoseFactory.degrees();

  // Poses
  private Pose startPoint;
  private Pose moveawayfromfrontwallblue;
  private Pose Park;

  // Path chains
  private Path startPointTOmoveawayfromfrontwallblue;
  private Path moveawayfromfrontwallblueTOPark;

  public leaveBaseRedLoad(
    final Follower follower,
    HardwareMap hw,
    Telemetry telemetry
  ) throws IOException {
    this.follower = follower;

    // Load poses
    startPoint = p.of(33.294, 134.249, -90);
    moveawayfromfrontwallblue = p.of(33.294, 119.100, -90);
    Park = p.of(12.713, 119.100, 0);

    follower.setPose(startPoint);

    buildPaths();

    addCommands(
      new WaitCommand(20000),
      new FollowPathCommand(follower, startPointTOmoveawayfromfrontwallblue),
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
      new FollowPathCommand(follower, moveawayfromfrontwallblueTOPark)
    );
  }

  public void buildPaths() {
    startPointTOmoveawayfromfrontwallblue = line(
      startPoint,
      moveawayfromfrontwallblue
    ).linear(Math.toRadians(-90), Math.toRadians(-90));

    moveawayfromfrontwallblueTOPark = line(
      moveawayfromfrontwallblue,
      Park
    ).linear(Math.toRadians(0), Math.toRadians(0));
  }
}
