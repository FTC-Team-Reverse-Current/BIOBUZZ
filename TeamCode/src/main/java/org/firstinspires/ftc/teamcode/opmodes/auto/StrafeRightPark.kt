package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.coroutine.command
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot

@NextAutonomous(name="Shoot Garden Collect")
class CloseAuto4(private val robot: BiobuzzBot) : NextOpMode(robot) {




    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(9.3593, 33.361, 90.0)
    private val path1 = poseFactory.of(35.8534, 33.1558, 90.0)
    private val point2Start = poseFactory.of(35.8534, 33.1558, 90.0)
    private val point2 = poseFactory.of(13.0974, 95.7595, 1800.0)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),



        )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }
}
