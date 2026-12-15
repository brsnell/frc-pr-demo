package frc.robot.subsystems;

import com.revrobotics.sim.SparkMaxSim;
import com.revrobotics.spark.SparkMax;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.wpilibj.simulation.FlywheelSim;
import edu.wpi.first.wpilibj.simulation.RoboRioSim;

/** Physics model of the intake roller. Only created when the robot runs in simulation. */
public class IntakeSim {
  // Placeholder roller inertia, with the motor driving the roller directly.
  private static final double kRollerInertiaKgMetersSquared = 0.0005;

  private final SparkMaxSim motorSim;
  private final FlywheelSim rollerSim;

  public IntakeSim(SparkMax motor) {
    DCMotor gearbox = DCMotor.getNEO(1);
    motorSim = new SparkMaxSim(motor, gearbox);
    rollerSim =
        new FlywheelSim(
            LinearSystemId.createFlywheelSystem(gearbox, kRollerInertiaKgMetersSquared, 1.0),
            gearbox);
  }

  public void update(double dtSeconds) {
    double busVolts = RoboRioSim.getVInVoltage();
    rollerSim.setInputVoltage(motorSim.getAppliedOutput() * busVolts);
    rollerSim.update(dtSeconds);
    motorSim.iterate(rollerSim.getAngularVelocityRPM(), busVolts, dtSeconds);
  }
}
