
import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext



case class RideOffer(passenger : Passenger,pickup : Location ,dropOff : Location , replyTo : ActorRef[ResultFragment])


final case class  RegisteredDriver (
    driver : Driver,
    actorRef : ActorRef[RideOffer] 
)


// object DriverActor : 
//     def apply() : Behavior[RideOffer] =



