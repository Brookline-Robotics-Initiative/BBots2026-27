package org.firstinspires.ftc.teamcode.Commands;

import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.Outtake;

public class RehomeOuttake extends CommandBase {

  private final Outtake outtake;
  private final ElapsedTime timer = new ElapsedTime();

  public RehomeOuttake(Outtake outtake) {
    this.outtake = outtake;
    addRequirements(outtake);
  }

  @Override
  public void initialize() {
    timer.reset();
    // outtake.stop();

    outtake.fall();
    outtake.stop();
  }

  @Override
  public boolean isFinished() {
    return timer.seconds() > 3;
  }

  @Override
  public void end(boolean interrupted) {
    // outtake.resetPid();
    outtake.stop();
    // outtake.resetPid();
    outtake.resetEncoder();
    // outtake.resetPid();
  }
}
