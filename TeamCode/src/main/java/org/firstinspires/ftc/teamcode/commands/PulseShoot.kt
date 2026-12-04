package org.firstinspires.ftc.teamcode.commands

import dev.nextftc.robot.coroutine.command
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.Transfer
import kotlin.math.abs

fun pulseShoot(transfer: Transfer, shooter: Shooter) = command {
    fork(shooter.pidShoot())
    while (true) {
        while ( abs(shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute) - shooter.getRPM() ) >= 150) {
            yield()
        }
        await(transfer.turnTransfer())
        yield()
    }
}.requiring(transfer, shooter).setPriority(1)