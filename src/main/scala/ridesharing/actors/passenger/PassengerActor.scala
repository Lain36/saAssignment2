import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import java.awt.Component.BaselineResizeBehavior



trait Request

case class RideRequest(passenger: Passenger, pickup : Location, dropOff : Location, actor : ActorRef[RideRequestReturn]) extends Request


object PassengerActor : 
    def apply(passenger : Passenger, dispatcher : ActorRef[RideRequest] ) : Behavior[RideRequestReturn] =  Behaviors.setup{context =>
        context.log.info(s"send request from passenger")
        dispatcher ! RideRequest(passenger, Location(21, 41), Location(100, 422), context.self)
        Behaviors.receive{(context, message) =>
            message match 
                case RideAssigned(driver, fare) =>
                    // println(s"ride info : ${info}")
                    context.log.info(s"ride assigned with driver : ( id : ${driver.id}, name : ${driver.name} ) ride fare : ${fare} ")
                    Behaviors.same

                case RideRequestRejected(info) =>
                    Behaviors.stopped
        }
    }




