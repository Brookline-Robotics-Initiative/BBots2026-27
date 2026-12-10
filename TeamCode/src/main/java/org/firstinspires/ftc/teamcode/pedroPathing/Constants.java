package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * Pedro Pathing 3.0 constants. The values below are placeholders: run the AutoTune procedures in
 * {@link Tuning} (see https://pedropathing.com/docs/pathing/tuning) and paste the generated configs
 * here. If you use a different drivetrain or localizer, swap the config classes and {@link
 * #createFollower} to match.
 */
public class Constants {

  public static MecanumConfig drivetrainConfig =
      new MecanumConfig(
          c -> {
            c.frontLeftName.set("frontLeftMotor");
            c.frontRightName.set("frontRightMotor");
            c.backLeftName.set("backLeftMotor");
            c.backRightName.set("backRightMotor");
            c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
            c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
            c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
            c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
          });

  public static PinpointConfig localizerConfig =
      new PinpointConfig(
          c -> {
            c.name.set("pinpoint");
            c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
            c.xPodOffset.set(-3.358056977039247);
            c.yPodOffset.set(-0.5627165441437969);
            c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
            c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
            c.globalDistanceUnit.set(DistanceUnit.INCH);
            c.offsetUnits.set(DistanceUnit.INCH);
          });

  public static ForesightConfig foresightConfig =
      new ForesightConfig(
          c -> {
            Controller primaryTranslationalForward = Controller.proportional(0.3336493873145687);
            Controller secondaryTranslationalForward = Controller.proportional(0.12327453333690912);
            Controller primaryTranslationalLateral = Controller.proportional(2.6494772845297185);
            Controller secondaryTranslationalLateral = Controller.proportional(0.9789110612968319);

            c.forwardTranslational.set(
                Controller.piecewise(secondaryTranslationalForward)
                    .put(2.5, primaryTranslationalForward));
            c.strafeTranslational.set(
                Controller.piecewise(secondaryTranslationalLateral)
                    .put(2.5, primaryTranslationalLateral));

            c.coast.set(Controller.proportionalFeedforward(0.01698289340536923));
            c.brake.set(Controller.proportionalFeedforward(0.014435459394563845));

            c.headingFeedback.set(Controller.proportional(3.9507831750002294));
            c.headingBrakeCoefficients.set(
                Vector2D.cartesian(0.053372563740497175, 0.003677050331196341));

            c.linearBrakeCoefficients.set(Matrix.diag(0.07768322845461112, 0.03377058182779621));
            c.quadraticBrakeCoefficients.set(
                Matrix.diag(0.001697524475216307, 0.0023024163878078824));

            c.maxAchievableForwardVelocity.set(63.95870955750437);
            c.maxAchievableStrafeVelocity.set(50.87670028294671);
            c.naturalForwardDeceleration.set(32.60757995342038);
            c.naturalStrafeDeceleration.set(56.74602631495175);
          });

  public static Follower createFollower(HardwareMap hardwareMap) {
    return new Follower(
        new PinpointLocalizer(hardwareMap, localizerConfig),
        new Mecanum(hardwareMap, drivetrainConfig),
        new Foresight(foresightConfig));
  }
}
