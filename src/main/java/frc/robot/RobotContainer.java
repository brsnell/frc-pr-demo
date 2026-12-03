package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.AutoIntake;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.Shooter;

public class RobotContainer {
  private final Intake intake = new Intake();
  private final Shooter shooter = new Shooter();
  private final CommandXboxController driver = new CommandXboxController(Constants.kDriverPort);

  public RobotContainer() {
    configureBindings();
  }

  private void configureBindings() {
    // A spins up the shooter.
    driver.a().onTrue(shooter.spinUp());
    // A also runs the intake.
    driver.a().onTrue(new AutoIntake(intake));
    // B stops the shooter.
    driver.b().onTrue(shooter.stop());
    // Hold X to run the intake by hand.
    driver.x().whileTrue(intake.collect());
  }
}