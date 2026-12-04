
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.NotUsed


object Main : 
    def apply(): Behavior[NotUsed] = Behaviors.setup { context =>
        val passengerBlackListActor = context.spawn(PassengerBlackListActor(), "blackListActor")
        val dispacher = context.spawn(Dispatcher(passengerBlackListActor), "dispacher")
        context.spawn(PassengerActor(dispacher), "passenger")
        Behaviors.empty
}


@main
def main(args: String*): Unit =
    println("test project")
    val system = ActorSystem(Main(), "RequestResponseDemo")
    Thread.sleep(300)
    system.terminate()
    