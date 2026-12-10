
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.NotUsed



object driverCreator : 
    def apply(driverManager : DriverManager): Behavior[NotUsed] = Behaviors.setup {context =>
        val drivers : List[RegisteredDriver]=  List(
            RegisteredDriver(
                Driver("test0", 0, Location(21, 31)), 
                context.spawn(DriverActor(), "driver0")
            ), 
            RegisteredDriver(
                Driver("test1", 1, Location(112, 433)), 
                context.spawn(DriverActor(), "driver1")
            ),
            RegisteredDriver(
                Driver("test2", 2, Location(9222, 1233)), 
                context.spawn(DriverActor(), "driver2")
            ),
            RegisteredDriver(
                Driver("test3", 3, Location(300, 245)), 
                context.spawn(DriverActor(), "driver3")
            )
        )

        drivers.foreach(driverManager.addDriver)
        Behaviors.empty
    }


object Main : 
    def apply(): Behavior[NotUsed] = Behaviors.setup { context =>
        var quadDriver = QuadDrivers(QuadBounds(Location(0,0), Location(10000, 10000)))
        val driverManager = new DriverManager(quadDriver)
        context.spawnAnonymous(driverCreator(driverManager))

        
        val passengerBlackListActor = context.spawn(PassengerBlackListActor(), "blackListActor")
        val dispacher = context.spawn(Dispatcher(passengerBlackListActor, driverManager), "dispacher")
        context.spawn(PassengerActor(dispacher), "passenger")
        Behaviors.empty
}


@main
def main(args: String*): Unit =
    



    println("test project")
    val system = ActorSystem(Main(), "RequestResponseDemo")
    Thread.sleep(300)
    system.terminate()
    