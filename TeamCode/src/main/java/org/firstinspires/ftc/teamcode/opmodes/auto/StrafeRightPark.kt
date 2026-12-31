package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.OpModeStorage

@NextAutonomous(name="StrafeRightPark")
class CloseAuto5(private val robot: BiobuzzBot) : NextOpMode(robot) {



    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(59.3183, 129.1164, 270.0)
    private val point1 = poseFactory.of(52.3505, 118.1171, 270.0)
    private val point2Start = poseFactory.of(52.3505, 118.1171, 270.0)
    private val point2 = poseFactory.of(10.9555, 117.4936, 0.0)

    fun path1(): Path = Paths.line(start, point1).linear(start, point1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)
init {
        robot.pedro.follower.setPose(start)
    }

    fun routine(): Command = sequential(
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
