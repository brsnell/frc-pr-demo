package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.subsystems.Intake;

/** Runs the intake roller and stops it once a game piece is seated. */
public class AutoIntake extends Command {
  private final Intake intake;

  public AutoIntake(Intake intake) {
    this.intake = intake;
    addRequirements(intake);
  }

  @Override
  public void initialize() {
    intake.setPercent(Constants.kIntakeSpeed);
  }

  @Override
  public boolean isFinished() {
    return intake.hasPiece();
  }

  @Override
  public void end(boolean interrupted) {
    intake.stop();
  }
}
