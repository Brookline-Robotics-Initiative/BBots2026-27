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
            c.xPodOffset.set(-4.544692152128445);
            c.yPodOffset.set(-1.8750986715001383);
            c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
            c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
            c.globalDistanceUnit.set(DistanceUnit.INCH);
            c.offsetUnits.set(DistanceUnit.INCH);
          });

  public static ForesightConfig foresightConfig =
      new ForesightConfig(
          c -> {
            Controller primaryTranslationalForward = Controller.proportional(0.2630412592764083);
            Controller secondaryTranslationalForward = Controller.proportional(0.09718671671073756);
            Controller primaryTranslationalLateral = Controller.proportional(0.6335900208299251);
            Controller secondaryTranslationalLateral = Controller.proportional(0.2340945828594995);

            c.forwardTranslational.set(
                Controller.piecewise(secondaryTranslationalForward)
                    .put(2.5, primaryTranslationalForward));
            c.strafeTranslational.set(
                Controller.piecewise(secondaryTranslationalLateral)
                    .put(2.5, primaryTranslationalLateral));

            c.coast.set(Controller.proportionalFeedforward(0.01582974061017997));
            c.brake.set(Controller.proportionalFeedforward(0.013455279518652975));

            c.headingFeedback.set(Controller.proportional(4.402865121753642));
            c.headingBrakeCoefficients.set(
                Vector2D.cartesian(0.05635691479560957, 0.003937657917813024));

            c.linearBrakeCoefficients.set(Matrix.diag(0.13557682088940703, 0.05233053070908516));
            c.quadraticBrakeCoefficients.set(
                Matrix.diag(-1.1138527447679523E-4, 0.0020554006735534055));

            c.maxAchievableForwardVelocity.set(67.61400486029845);
            c.maxAchievableStrafeVelocity.set(57.18140176973726);
            c.naturalForwardDeceleration.set(29.3262217712602);
            c.naturalStrafeDeceleration.set(57.932657645353544);
          });

  public static Follower createFollower(HardwareMap hardwareMap) {
    return new Follower(
        new PinpointLocalizer(hardwareMap, localizerConfig),
        new Mecanum(hardwareMap, drivetrainConfig),
        new Foresight(foresightConfig));
  }
}
