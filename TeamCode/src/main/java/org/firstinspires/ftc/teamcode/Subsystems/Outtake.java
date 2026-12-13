package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.Motor.ZeroPowerBehavior;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Utils.Utils;

public class Outtake extends SubsystemBase {
  private final MotorEx outtakeMotor;
  private final Motor.Encoder encoder;
  private final double MAX_VELOCITY = Constants.OuttakeConstants.OUTTAKE_MAX_VELOCITY;
  private final double MIN_VELOCITY = 1;
  private final int RESET_POSITION = Constants.OuttakeConstants.OUTTAKE_START_POSITION;
  private int lastShootPosition = 0;
  private final double tolerance = 1; // TUNE
  private final double kP = 0.035;
  private final double kI = 0.05;
  private final double kD = 0.0025;
  private final double kF = 0;

  private int homePos = 0;
  // private boolean isMovingToTarget = false;

  public Telemetry telemetry;

  private final PIDFController pidf;

  public Outtake(final HardwareMap hwMap, final Telemetry telemetry) {
    this.telemetry = telemetry;
    outtakeMotor =
        new MotorEx(
            hwMap,
            Constants.OuttakeConstants.OUTTAKE_ID,
            Motor.GoBILDA.BARE); // TODO add motor type
    encoder = outtakeMotor.encoder;
    encoder.overrideResetPos(homePos);
    outtakeMotor.setRunMode(
        Motor.RunMode
            .RawPower); // keep track of the encoder position and do control loop -- control loop
    // runs with pid and tuning is manual
    // outtakeMotor.setZeroPowerBehavior(ZeroPowerBehavior.BRAKE);
    // outtakeMotor.setBuffer(0.8); // will get higher later
    pidf = new PIDFController(kP, kI, 0, 0); // TUNE
    lastShootPosition = outtakeMotor.getCurrentPosition();
    // outtakeMotor.setInverted(true);
  }

  /*public void setVelocity(final double velocity) {
    if (velocity >= MIN_VELOCITY && velocity <= MAX_VELOCITY) {
      outtakeMotor.setVelocity(velocity);
    }
  }*/
  private int getCyclePosition() {
    return Math.abs(outtakeMotor.getCurrentPosition() % 28);
  }

  private int getCycleError() {
    int cpr = (int) outtakeMotor.getCPR();
    int k = Constants.OuttakeConstants.OUTTAKE_START_POSITION - getPosition();
    return Math.floorMod(k + cpr / 2, cpr) - cpr / 2;
  }

  public void setPosition() {
    int error = getCycleError();
    double power = pidf.calculate(-error, 0) - kD * outtakeMotor.getVelocity();
    if (!isAtTarget(error)) {
      power += kF * Math.signum(error);
    }
    outtakeMotor.set(Utils.clamp(power, -0.125, 0.125));
  }

  public void resetPid() {
    pidf.reset();
  }

  private boolean isAtTarget(int error) {
    return Utils.isWithinTolerance(0, error, tolerance);
  }

  public boolean atPosition() {
    return isAtTarget(getCycleError());
  }

  // rotations measures what direction and how far the outtake paddle
  public boolean isPassed(double rotations) {
    // should move
    return (getPosition() >= (lastShootPosition + outtakeMotor.getCPR() * rotations));
  }

  public int getPosition() {
    return outtakeMotor.getCurrentPosition();
  }

  public void shoot() {
    resetPid();
    lastShootPosition = getPosition();
    outtakeMotor.setVelocity(MAX_VELOCITY);
  }

  @Override
  public void periodic() {
    // telemetry.addData("outtake position", getCyclePosition());
    // telemetry.addData("outtake error", getCycleError());
    // telemetry.addData("outtake power", outtakeMotor.get());
    // telemetry.addData("at position", atPosition());
    // telemetry.update();
  }

  public void stop() {
    resetPid();
    outtakeMotor.set(0);
  }

  public void resetEncoder() {
    resetPid();
    homePos += getPosition();
    outtakeMotor.resetEncoder();
    outtakeMotor.setZeroPowerBehavior(ZeroPowerBehavior.BRAKE);
    lastShootPosition = 0;
  }

  public void fall() {
    resetPid();
    outtakeMotor.setZeroPowerBehavior(ZeroPowerBehavior.FLOAT);
  }
}
