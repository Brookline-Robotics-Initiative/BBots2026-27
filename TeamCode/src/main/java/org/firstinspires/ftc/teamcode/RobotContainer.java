package org.firstinspires.ftc.teamcode;

import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.CommandScheduler;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.ParallelCommandGroup;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.button.GamepadButton;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;
import com.turtletracerlib.TurtleTracerLiveView;
import com.turtletracerlib.pathing.NamedCommands;
import java.io.IOException;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.AutoChooser;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.TelemetryCalibration;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.leaveBaseBlueGarden;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.leaveBaseBlueLoad;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.leaveBaseRedGarden;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.leaveBaseRedLoad;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.shootTwoBlueGarden;
import org.firstinspires.ftc.teamcode.Commands.AutoCommands.shootTwoRedGarden;
// import org.firstinspires.ftc.teamcode.Commands.ResetOuttakeCommand;
import org.firstinspires.ftc.teamcode.Commands.DriveCommand;
import org.firstinspires.ftc.teamcode.Commands.ExpelBothCommand;
import org.firstinspires.ftc.teamcode.Commands.IntakeAndStoreCommand;
import org.firstinspires.ftc.teamcode.Commands.MaintainOuttakeCommand;
import org.firstinspires.ftc.teamcode.Commands.OuttakeCommand;
import org.firstinspires.ftc.teamcode.Commands.RehomeOuttake;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Outtake;
import org.firstinspires.ftc.teamcode.Subsystems.Storage;

public class RobotContainer {
  // Subsystems
  private Drivetrain drive;
  private Drivetrain autoDrive;
  private Outtake outtake;
  private Intake intake;
  private Storage storage;

  private PinpointLocalizer pinpoint;

  // Dependencies
  private final HardwareMap hardwareMap;
  private final Telemetry telemetry;
  private final GamepadEx gamepad1;
  private final GamepadEx gamepad2;
  private final CommandOpMode JavaBot;

  public enum gameMode {
    Auto,
    TeleOp
  }

  private gameMode currentGameMode = null;

  public enum AutoMode { // Enum of all valid autonomous modes
    ExampleAuto,
    DoNothingAuto,
    hive1,
    leaveBaseBlueGarden,
    leaveBaseBlueLoad,
    leaveBaseRedGarden,
    leaveBaseRedLoad,
    shootTwoBlueGarden,
    shootTwoRedGarden,
    TelemetryCalibrationAuto;
  }

  private AutoMode currentAuto;

  public RobotContainer(
      final HardwareMap hardwareMap,
      final Gamepad gamepad1,
      final Gamepad gamepad2,
      final Telemetry telemetry,
      final CommandOpMode JavaBot) {
    this.hardwareMap = hardwareMap;
    this.gamepad1 = new GamepadEx(gamepad1);
    this.gamepad2 = new GamepadEx(gamepad2);
    this.telemetry = telemetry;
    this.JavaBot = JavaBot;
  }

  public CommandOpMode getJavaBot() {
    return JavaBot;
  }

  public void initializeSubsystems() {
    //    pinpoint = new PinpointLocalizer(hardwareMap, new PinpointConfig()); FIXME: This isn't
    // being implemented
    drive = new Drivetrain(hardwareMap, telemetry, currentGameMode);
    autoDrive = new Drivetrain(hardwareMap, telemetry, currentGameMode);
    intake = new Intake(hardwareMap, telemetry);
    outtake = new Outtake(hardwareMap, telemetry);
    storage = new Storage(hardwareMap, telemetry);

    // Register subsystems with scheduler
    CommandScheduler.getInstance().registerSubsystem(intake, storage, outtake, drive, autoDrive);
  }

  public void configureTeleOp() {
    currentGameMode = gameMode.TeleOp;
    initializeSubsystems();

    outtake.resetPid();

    // Default commands
    drive.setDefaultCommand(new DriveCommand(drive, gamepad1));
    outtake.setDefaultCommand(new MaintainOuttakeCommand(outtake));
    //    outtake.setDefaultCommand(new OuttakeCommand(outtake));
    // Button bindings
    configureButtonBindings();
  }

  public void configureAuto() {
    currentGameMode = gameMode.Auto;
    initializeSubsystems();
    // 1. Start the Live View server
    TurtleTracerLiveView.getInstance().start();
    // 2. Link the Follower so Live View can read the pose
    TurtleTracerLiveView.getInstance().setFollower(drive.getFollower());
    registerNamedCommands();

    // Schedule Auto Chooser
    CommandScheduler.getInstance().schedule(new AutoChooser(this, gamepad1, telemetry));
  }

  private void configureButtonBindings() {
    // Gamepad 1 buttons
    new GamepadButton(gamepad1, GamepadKeys.Button.A)
        .whenHeld(new IntakeAndStoreCommand(intake, storage));
    new GamepadButton(gamepad1, GamepadKeys.Button.Y)
        .whenHeld(new ExpelBothCommand(intake, storage));
    // new GamepadButton(gamepad1, GamepadKeys.Button.B)
    //     .whenPressed(
    //         new ParallelCommandGroup(
    //             new InstantCommand(() -> intake.stop(), intake),
    //             new InstantCommand(() -> storage.stop(), storage)));
    // Gamepad 2 buttons
    new GamepadButton(gamepad2, GamepadKeys.Button.A).whenPressed(new OuttakeCommand(outtake));
    // new GamepadButton(gamepad2, GamepadKeys.Button.B).whenPressed(new
    // ResetOuttakeCommand(outtake));
    new GamepadButton(gamepad2, GamepadKeys.Button.X)
        .whenPressed(
            new SequentialCommandGroup(
                new InstantCommand(() -> outtake.stop(), outtake),
                new InstantCommand(() -> outtake.fall(), outtake),
                new InstantCommand(() -> outtake.resetPid(), outtake)));
    new GamepadButton(gamepad2, GamepadKeys.Button.DPAD_DOWN)
        .whenPressed(new RehomeOuttake(outtake));

    new GamepadButton(gamepad2, GamepadKeys.Button.START)
        .whenPressed(new InstantCommand(() -> drive.resetYaw()));
  }

  public void scheduleAutoCommands(final AutoMode selectedAutoMode) {
    telemetry.addData("Starting Auto Mode", selectedAutoMode);
    telemetry.update();

    try {
      if (selectedAutoMode == AutoMode.DoNothingAuto) {
        CommandScheduler.getInstance().schedule(new InstantCommand());
      } else if (selectedAutoMode == AutoMode.leaveBaseBlueGarden) {
        CommandScheduler.getInstance()
            .schedule(new leaveBaseBlueGarden(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.leaveBaseBlueLoad) {
        CommandScheduler.getInstance()
            .schedule(new leaveBaseBlueLoad(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.leaveBaseRedGarden) {
        CommandScheduler.getInstance()
            .schedule(new leaveBaseRedGarden(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.leaveBaseRedLoad) {
        CommandScheduler.getInstance()
            .schedule(new leaveBaseRedLoad(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.shootTwoBlueGarden) {
        CommandScheduler.getInstance()
            .schedule(new shootTwoBlueGarden(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.shootTwoRedGarden) {
        CommandScheduler.getInstance()
            .schedule(new shootTwoRedGarden(autoDrive.getFollower(), hardwareMap, telemetry));
      } else if (selectedAutoMode == AutoMode.TelemetryCalibrationAuto) {
        CommandScheduler.getInstance()
            .schedule(new TelemetryCalibration(autoDrive.getFollower(), hardwareMap, telemetry));
      }
    } catch (final IOException error) {
      telemetry.addLine("A critical IOException error has occurred. Doing nothing. ");
      telemetry.addLine(error.toString());
      telemetry.update();
      CommandScheduler.getInstance().schedule(new InstantCommand());
    }
  }

  private void registerNamedCommands() {

    // Register  commands
    // NamedCommands.registerCommand(
    // "IntakeOn", new InstantCommand(() -> intake.intake()), "Turn intake on (intake mode)");
    NamedCommands.registerCommand(
        "IntakeCommand",
        () -> CommandScheduler.getInstance().schedule(new IntakeAndStoreCommand(intake, storage)));
    NamedCommands.registerCommand(
        "OuttakeCommand",
        () ->
            CommandScheduler.getInstance().schedule(new OuttakeCommand(outtake).withTimeout(2000)));
    NamedCommands.registerCommand(
        "StopIntake",
        () ->
            CommandScheduler.getInstance()
                .schedule(
                    new ParallelCommandGroup(
                        new InstantCommand(() -> intake.stop(), intake),
                        new InstantCommand(() -> storage.stop(), storage))));
    // NamedCommands.registerCommand(
    //     "StopOuttake",
    //     () -> CommandScheduler.getInstance().schedule(new InstantCommand(outtake::stop,
    // outtake)));
    NamedCommands.listAllCommands(telemetry);
  }

  public void run() {

    if (currentGameMode == gameMode.TeleOp) {
      gamepad1.readButtons();
      gamepad2.readButtons();
    }

    if (currentGameMode == gameMode.Auto) {
      // Set default command
      outtake.setDefaultCommand(new MaintainOuttakeCommand(outtake));
    }
  }
}
