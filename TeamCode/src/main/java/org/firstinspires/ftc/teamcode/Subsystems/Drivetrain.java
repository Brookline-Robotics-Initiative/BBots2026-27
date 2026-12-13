package org.firstinspires.ftc.teamcode.Subsystems;

import static org.firstinspires.ftc.teamcode.pedroPathing.Constants.createFollower;

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.hardware.RevIMU;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.RobotContainer;

public class Drivetrain extends SubsystemBase {
  // Declare our motors
  private final MotorEx frontLeftMotor;
  private final MotorEx backLeftMotor;
  private final MotorEx frontRightMotor;
  private final MotorEx backRightMotor;

  private final Follower follower;

  private final RevIMU revIMU;

  private final Telemetry telemetry;

  private double fieldHeadingOffset = 0.0;

  private final HardwareMap hwMap;

  private MecanumDrive drive = null;

  public Drivetrain(
      final HardwareMap hwMap, final Telemetry telemetry, final RobotContainer.gameMode gameMode) {
    this.hwMap = hwMap;
    this.telemetry = telemetry;

    frontLeftMotor =
        new MotorEx(hwMap, Constants.DriveConstants.FRONT_LEFT_MOTOR_ID, Motor.GoBILDA.RPM_312);
    backLeftMotor =
        new MotorEx(hwMap, Constants.DriveConstants.BACK_LEFT_MOTOR_ID, Motor.GoBILDA.RPM_312);
    frontRightMotor =
        new MotorEx(hwMap, Constants.DriveConstants.FRONT_RIGHT_MOTOR_ID, Motor.GoBILDA.RPM_312);
    backRightMotor =
        new MotorEx(hwMap, Constants.DriveConstants.BACK_RIGHT_MOTOR_ID, Motor.GoBILDA.RPM_312);

    frontLeftMotor.setInverted(false);
    backLeftMotor.setInverted(false);

    frontLeftMotor.setRunMode(Motor.RunMode.VelocityControl);
    frontRightMotor.setRunMode(Motor.RunMode.VelocityControl);
    backLeftMotor.setRunMode(Motor.RunMode.VelocityControl);
    backRightMotor.setRunMode(Motor.RunMode.VelocityControl);

    revIMU = new RevIMU(hwMap, Constants.DriveConstants.IMU_ID);

    revIMU.init();

    final IMU.Parameters parameters =
        new IMU.Parameters(
            new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.LEFT));

    drive = new MecanumDrive(frontLeftMotor, frontRightMotor, backLeftMotor, backRightMotor);
    if (gameMode == RobotContainer.gameMode.Auto) {
      follower = createFollower(hwMap);
      telemetry.addData("Follower: ", "auto");
    } else {
      follower = null;
      telemetry.addData("Follower: ", gameMode);
      telemetry.addData("FrontL direction:", frontLeftMotor.getInverted());
    }
  }

  public void resetYaw() {
    revIMU.reset();
    setFieldHeadingOffset(0);
  }

  public double getBotHeading() {
    final double botHeading = revIMU.getHeading() - fieldHeadingOffset;
    return botHeading;
  }

  public void setFieldHeadingOffset(final double newOffset) {
    fieldHeadingOffset = newOffset;
  }

  public void setSpeeds(final double fl, final double bl, final double fr, final double br) {
    frontLeftMotor.set(fl);
    backLeftMotor.set(bl);
    frontRightMotor.set(fr);
    backRightMotor.set(br);
  }

  public void setRunMode(Motor.RunMode runMode) {
    frontLeftMotor.setRunMode(runMode);
    backLeftMotor.setRunMode(runMode);
    frontRightMotor.setRunMode(runMode);
    backRightMotor.setRunMode(runMode);
  }

  public void stopMotors() { // Stops all motors
    setRunMode(Motor.RunMode.RawPower);
    setSpeeds(0, 0, 0, 0);
    setRunMode(Motor.RunMode.VelocityControl);
    ;
  }

  public void driveRobotCentric(final GamepadEx Controller) {
    driveRobotCentric(-Controller.getLeftY(), Controller.getLeftX(), Controller.getRightX());
  }

  public void driveRobotCentric(final double forward, final double strafe, final double rotate) {
    drive.driveRobotCentric(strafe, forward, rotate);
  }

  public void driveFieldCentric(final GamepadEx Controller) {
    driveFieldCentric(
        -Controller.getLeftY() * 0.5,
        -Controller.getLeftX() * 0.5,
        -(Controller.getRightX() * 0.5));
  }

  public void driveFieldCentric(final double forward, final double strafe, final double rotate) {

    drive.driveFieldCentric(strafe, forward, rotate, revIMU.getRotation2d().getDegrees(), false);
  }

  public Follower getFollower() {
    return follower;
  }

  @Override
  public void periodic() {
    if (follower != null) follower.update();
  }
}
