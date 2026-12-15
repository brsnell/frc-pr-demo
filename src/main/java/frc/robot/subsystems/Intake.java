package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;

/**
 * Intake roller subsystem.
 *
 * The roller motor is limited to {@link Constants#kIntakeCurrentLimit} amps, and a beam break
 * sensor tells us when a game piece is inside.
 */
public class Intake extends SubsystemBase implements AutoCloseable {
  private final SparkMax motor = new SparkMax(Constants.kIntakeMotorId, MotorType.kBrushless);
  private final DigitalInput beamBreak = new DigitalInput(Constants.kIntakeBeamBreakPort);
  private final int currentLimitAmps = Constants.kIntakeCurrentLimit;
  private final IntakeSim sim = RobotBase.isSimulation() ? new IntakeSim(motor) : null;

  public Intake() {
    SparkMaxConfig config = new SparkMaxConfig();
    config.smartCurrentLimit(currentLimitAmps).idleMode(IdleMode.kBrake);
    motor.configure(config, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
  }

  /** Runs the roller at the given percent output. */
  public void setPercent(double percent) {
    motor.set(percent);
  }

  public void stop() {
    motor.stopMotor();
  }

  /** True when the beam break sees a game piece. The sensor reads false when it is blocked. */
  public boolean hasPiece() {
    return !beamBreak.get();
  }

  public int getCurrentLimitAmps() {
    return currentLimitAmps;
  }

  /** Runs the roller until a game piece is inside, and always stops the roller when it ends. */
  public Command collect() {
    return run(() -> setPercent(Constants.kIntakeSpeed)).until(this::hasPiece).finallyDo(interrupted -> stop());
  }

  @Override
  public void simulationPeriodic() {
    sim.update(0.020);
  }

  @Override
  public void close() {
    beamBreak.close();
    motor.close();
  }
}
