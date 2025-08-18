
package frc.robot.SubSystem;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;

public class InfraVermelho extends SubsystemBase {
  private DigitalInput sensor;

  /** Creates a new InfraVermelho. */
  public InfraVermelho() {
    sensor = new DigitalInput(Constants.InfraDio);
  }
  public boolean isObjectDetected() {
    return !sensor.get(); // Invertido porque o sensor retorna true quando não detecta nada
  }

  @Override
  public void periodic() {
    System.out.println("sensor.get(): " + sensor.get() + " | isObjectDetected(): " + isObjectDetected());
  }
}
