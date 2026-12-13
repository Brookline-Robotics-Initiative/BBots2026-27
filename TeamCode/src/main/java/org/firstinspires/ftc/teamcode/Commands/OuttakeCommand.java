package org.firstinspires.ftc.teamcode.Commands;

import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.Outtake;

public class OuttakeCommand extends CommandBase {

  private final Outtake outtake;
  private ElapsedTime timer = new ElapsedTime();

  public OuttakeCommand(Outtake outtake) {
    this.outtake = outtake;
    addRequirements(outtake);
  }

  @Override
  public void initialize() {
    outtake.shoot();
    timer.reset();
  }

  @Override
  public void execute() {
    if (outtake.isPassed(3)) {
      outtake.stop();
    }
  }

  @Override
  public boolean isFinished() {
    return (outtake.isPassed(5)) || (timer.seconds() >= 2.0);
  }

  @Override
  public void end(boolean interrupted) {
    outtake.stop();
    // outtake.resetPid();
  }
}
