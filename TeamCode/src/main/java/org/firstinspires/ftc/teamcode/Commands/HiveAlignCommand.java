package org.firstinspires.ftc.teamcode.Commands;

import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Alliance;
import org.firstinspires.ftc.teamcode.RobotContainer.Hive;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class HiveAlignCommand extends CommandBase {
  private final Drivetrain drive;
  private Hive hive;
  private Alliance alliance;
  private Telemetry telemetry;
  private Pose currPose;
  private Pose targetPose;

  private final double tolerance = 0.1;

  public HiveAlignCommand(final Drivetrain drive, Hive hive, Telemetry telemetry) {
    this.drive = drive;
    this.hive = hive;
    this.telemetry = telemetry;
    addRequirements(drive);
  }

  @Override
  public void initialize() {
    currPose = drive.getPose();

    if (alliance.getAlliance() == Alliance.alliance.RedAlliance) {
      if (hive == Hive.GardenHive) {
        // targetPose = ___

      } else if (hive == Hive.ParkHive) {
        // targetPose = ___
      }

    } else if (alliance.getAlliance() == Alliance.alliance.BlueAlliance) {
      if (hive == Hive.GardenHive) {
        // targetPose = ___
      } else if (hive == Hive.ParkHive) {
        // targetPose = ___
      }
    }
  }

  @Override
  public void execute() {
    double delta_x = Math.min(targetPose.x() - currPose.x(), 1.0); // caps it at 1
    double delta_y = Math.min(targetPose.y() - currPose.y(), 1.0);
    double delta_heading =
        Math.min(
            targetPose.heading() - currPose.heading(),
            360); // TODO: use limelight for heading?? test! change 360
    telemetry.addData("Current Pose:", currPose);
    telemetry.addData("Target Pose:", targetPose);

    if (!Utils.isWithinTolerance(0, delta_x, tolerance)
        || !Utils.isWithinTolerance(0, delta_y, tolerance)) {
      drive.getFollower().manual(delta_x, delta_y, 0); // CHANGE HEADING??
    } else {
      drive.stopMotors();
    }
  }

  @Override
  public void end(final boolean interrupted) {}

  @Override
  public boolean isFinished() {
    return false;
  }
}

/* TODO:
 * in constants, add something for the different positionsd
 * see if you need to change the heading ever (liemlgiht or here?)
 */
