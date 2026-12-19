package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths.line
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.commands.pulseShoot
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot


@NextAutonomous(name = "Move and Shoot")
class MoveAndShoot(private val robot: BiobuzzBot) : NextOpMode(robot) {

    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(10.9343, 34.3671, 90.0)
    private val path1 = poseFactory.of(56.2101, 7.8471, 90.0)
    private val point2 = poseFactory.of(5.7962, 99.5657, 90.0)

    fun path1(): Path = line(start, path1).linear(start, path1)

    fun path2(): Path = line(path1, point2).constant(point2)

     init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(2000.0)),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),


    )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }
}