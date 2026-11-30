package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

@TeleOp(name = "EncoderOpMode", group = "TeleOp")
public class EncoderOpMode extends LinearOpMode {
  @Override
  public void runOpMode() {
    // Initialize hardware here.
    MotorEx encoderMotor = new MotorEx(hardwareMap, "encoderMotor", Motor.GoBILDA.RPM_312);
    encoderMotor.setRunMode(Motor.RunMode.RawPower);
    telemetry.addData("Status", "Initialized");
    telemetry.update();

    waitForStart();

    while (opModeIsActive()) {
      encoderMotor.set(0.1);
      telemetry.addData("position: ", encoderMotor.getCurrentPosition());
      telemetry.update();
    }
  }
}
