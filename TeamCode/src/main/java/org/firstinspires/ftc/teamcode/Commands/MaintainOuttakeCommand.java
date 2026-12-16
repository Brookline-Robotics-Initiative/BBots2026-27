package org.firstinspires.ftc.teamcode.Commands;

import com.seattlesolvers.solverslib.command.CommandBase;
import com.seattlesolvers.solverslib.command.Robot;
import org.firstinspires.ftc.teamcode.Subsystems.Outtake;

public class MaintainOuttakeCommand extends CommandBase {

  private final Outtake outtake;

  public MaintainOuttakeCommand(Outtake outtake) {
    this.outtake = outtake;
    addRequirements(outtake);
  }

  @Override
  public void initialize() {
    outtake.resetPid();
  }

  @Override
  public void execute() {
    if (!Robot.isDisabled) {
      outtake.setPosition();
    }
  }

  @Override
  public boolean isFinished() {
    return false;
  }

  @Override
  public void end(boolean interrupted) {}
}
