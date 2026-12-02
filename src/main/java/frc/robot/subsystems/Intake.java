package frc.robot.subsystems;

import frc.robot.Constants;

/**
 * Intake roller subsystem.
 *
 * In a full WPILib project this would extend SubsystemBase and apply
 * {@link Constants#kIntakeCurrentLimit} when configuring the motor.
 */
public class Intake {
  private final int currentLimitAmps = Constants.kIntakeCurrentLimit;

  public void configure() {
    // motor.setSmartCurrentLimit(currentLimitAmps);
  }

  public int getCurrentLimitAmps() {
    return currentLimitAmps;
  }
}
