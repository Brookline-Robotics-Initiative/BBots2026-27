import com.seattlesolvers.solverslib.command.CommandBase;
import org.firstinspires.ftc.teamcode.Subsystems.Outtake;

public class MaintainOuttakeCommand extends CommandBase {

  private final Outtake outtake;

  public MaintainOuttakeCommand(Outtake outtake) {
    this.outtake = outtake;
    addRequirements(outtake);
  }

  @Override
  public void execute() {
    outtake.setPosition();
  }
}
