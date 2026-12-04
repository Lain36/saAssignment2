import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors



trait Request

case class RideRequest(passenger: Passenger, pickup : Location, dropOff : Location, actor : ActorRef[RideRequestReturn]) extends Request


object PassengerActor : 
    def apply(dispatcher : ActorRef[RideRequest] ) : Behavior[RideRequestReturn] =  Behaviors.setup{context =>
        dispatcher ! RideRequest(Passenger("test", 2), Location(0.1, 3.4), Location(7.1, 4.2), context.self)
        Behaviors.receive{(context, message) =>
            message match 
                case RideComplited(info) =>
                    println(s"ride info : ${info}")
                    Behaviors.same
        }
    }




