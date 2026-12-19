import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands
import com.pedropathing.paths.Path
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.BiobuzzBot
import org.firstinspires.ftc.teamcode.INTAKE_VOLTAGE
import org.firstinspires.ftc.teamcode.OpModeStorage
import org.firstinspires.ftc.teamcode.commands.pulseShoot

class CloseAuto(private val robot: BiobuzzBot) : NextOpMode(robot) {


    private val poseFactory = PoseFactory.degrees().mirrorX(70.75)

    private val start = poseFactory.of(107.0687, 10.8442, 90.0)
    private val path1 = poseFactory.of(84.5519, 26.309, 90.0)
    private val point2Start = poseFactory.of(84.5519, 26.309, 90.0)
    private val point2 = poseFactory.of(105.9089, 11.0618, 0.0)
    private val point3Start = poseFactory.of(105.9089, 11.0618, 0.0)
    private val point3 = poseFactory.of(133.2418, 8.5791, 0.0)
    private val point4 = poseFactory.of(105.4729, 91.202, 108.5771)
    private val point5 = poseFactory.of(136.0457, 98.9586, 14.2359)

    fun path1(): Path = Paths.line(start, path1).linear(start, path1)

    fun path2(): Path = Paths.line(point2Start, point2).linear(point2Start, point2)

    fun path3(): Path = Paths.line(point3Start, point3).linear(point3Start, point3)

    fun path4(): Path = Paths.line(point3, point4).tangent()

    fun path5(): Path = Paths.line(point4, point5).tangent()

    init {
        robot.pedro.follower.setPose(start)
    }

    fun routine() = sequential(
        PedroCommands.follow(robot.pedro.follower, path1()).requiring(robot.pedro),
        pulseShoot(robot.transfer, robot.shooter, robot.sizer).raceWith(waitMs(2000.0)),
        PedroCommands.follow(robot.pedro.follower, path2()).requiring(robot.pedro),
        robot.intake.setVoltage(INTAKE_VOLTAGE).raceWith(waitMs(2000.0)),
        PedroCommands.follow(robot.pedro.follower, path3()).requiring(robot.pedro),
        robot.intake.setVoltage (0.0),
        PedroCommands.follow(robot.pedro.follower, path4()).requiring(robot.pedro),
        PedroCommands.follow(robot.pedro.follower, path5()).requiring(robot.pedro),

        )

    override fun start() {
        routine().schedule()
    }

    override fun end() {
        OpModeStorage.autonomousEndPose = robot.pedro.follower.pose()
    }
}
