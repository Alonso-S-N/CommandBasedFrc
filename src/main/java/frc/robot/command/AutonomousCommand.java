// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.command;

import java.nio.channels.Channel;
import java.util.zip.Inflater;
import com.ctre.phoenix.motorcontrol.ControlMode;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.Constants;
import frc.robot.SubSystem.BracinSub;
import frc.robot.SubSystem.Drive;
import frc.robot.SubSystem.InfraVermelho;

public class AutonomousCommand extends Command {
  private double vel;
  private boolean finished,recuando = false;
  private DigitalInput sensor;
  BracinSub braceta;

  private boolean detected;

  private final InfraVermelho infra;

  Timer SensorTime = new Timer();

  private boolean levantandoBraco = false;
  private Timer bracoTimer = new Timer();
  
  Timer timer = new Timer();
 // Encoder encoder = new Encoder(0, 1);
  private Drive driveSubsystem;
  public AutonomousCommand(Drive driveSubsystem, BracinSub braceta,InfraVermelho infra) {
    this.driveSubsystem = driveSubsystem;
    this.infra = infra;
    this.braceta = braceta;
    //encoder.setDistancePerPulse(0.05);

    addRequirements(driveSubsystem,braceta);
  }

  public void mexe() {
    vel = Constants.autonomousLoc;

    driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, vel);
    driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, vel);

    if (timer.get() >= Constants.autonomousTaxi) {
        stopDrive();
    }
}

  public void MexePraBack() {
    // Só inicia se não estiver recuando ainda
    if (!recuando) {
        recuando = true;
        SensorTime.reset();
        SensorTime.start();
        System.out.println("[Sensor] Objeto detectado - iniciando recuo.");
    }

    // Continua recuando até acabar o tempo
    if (recuando) {
        driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, Constants.autonomousLocNeg);
        driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, Constants.autonomousLocNeg);
        driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, Constants.autonomousLocNeg);
        driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, Constants.autonomousLocNeg);

   if (SensorTime.get() >= 1.0) {
       stopDrive();
       recuando = false;

       levantandoBraco = true;
       bracoTimer.reset();
       bracoTimer.start();

       System.out.println("[Sensor] Recuo finalizado. Iniciando levantamento do braço.");
        }
    }
}


private void stopDrive() {
    vel = 0;
    driveSubsystem.m_leftDrive.set(ControlMode.PercentOutput, 0);
    driveSubsystem.m_leftDrive2.set(ControlMode.PercentOutput, 0);
    driveSubsystem.m_rightDrive.set(ControlMode.PercentOutput, 0);
    driveSubsystem.m_rightDrive2.set(ControlMode.PercentOutput, 0);
    SensorTime.reset();

    System.out.println("STOP DRIVE CALLED!");
}
  
  @Override
  public void initialize() {
    SensorTime.reset();
    timer.reset();
    timer.start();
  }


  @Override
  public void execute() {
      detected = infra.isObjectDetected();
  
      if (recuando) {
          // Se já está recuando, continua recuando
          MexePraBack();
      } 
      else if (infra.isObjectDetected()) {
          // Se detectou agora, inicia recuo
          MexePraBack();
      } 
      else {
          // Se não está recuando e não detectou nada, avança
          mexe();
      } if (levantandoBraco){
        System.out.println("Tentando levantar braço: " + bracoTimer.get());
        if (bracoTimer.get() < 2.0){
          braceta.MexePruOutro();
        } else {
          braceta.StopBraceta();
          levantandoBraco = false; // Só levanta uma vez por recuo
          System.out.println("[Sensor] Levantamento do braço finalizado.");
          
       }
     }
  
      SmartDashboard.putBoolean("sensor", infra.isObjectDetected());
      SmartDashboard.putNumber("Speed", vel);
      SmartDashboard.putBoolean("detectado?", detected);
    }
  

  
  @Override
  public void end(boolean interrupted) {
    stopDrive();
  }

  @Override
  public boolean isFinished() {
   finished = timer.get() >= Constants.autonomousTime;
  SmartDashboard.putBoolean("Auto Finished", finished);
  return finished;
  }
}
