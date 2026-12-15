package frc.robot.subsystems;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.simulation.DIOSim;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntakeTest {
  private Intake intake;
  private DIOSim beamBreak;

  @BeforeEach
  void setup() {
    assert HAL.initialize(500, 0);
    intake = new Intake();
    beamBreak = new DIOSim(Constants.kIntakeBeamBreakPort);
    beamBreak.setValue(true); // true means the beam is clear
  }

  @AfterEach
  void tearDown() {
    CommandScheduler.getInstance().unregisterAllSubsystems();
    intake.close();
  }

  @Test
  void seesNoPieceWhenBeamIsClear() {
    assertFalse(intake.hasPiece());
  }

  @Test
  void seesPieceWhenBeamIsBlocked() {
    beamBreak.setValue(false);
    assertTrue(intake.hasPiece());
  }
}
