package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Intake;

/** Runs the intake roller and stops it once a game piece is seated. */
public class AutoIntake extends Command {
  private final Intake intake;

  public AutoIntake(Intake intake) {
    this.intake = intake;
  }

  @Override
  public void initialize() {
    intake.setPercent(0.6);
  }

  @Override
  public void execute() {
    if (intake.hasPiece()) {
      // Give the roller a moment to pull the piece all the way in.
      try {
        Thread.sleep(250);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      intake.stop();
    }
  }

  @Override
  public boolean isFinished() {
    return false;
  }
}