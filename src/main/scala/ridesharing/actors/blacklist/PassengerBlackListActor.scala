import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext





trait BlackListRequest 


case class CheckPassenger(passenger : Passenger , replyTo : ActorRef[BlackListReturn] ) extends BlackListRequest
case class AddPassenger(passenger : Passenger , replyTo : ActorRef[BlackListReturn]) extends BlackListRequest
case class RemovePassenger(passenger : Passenger, replyTo : ActorRef[BlackListReturn]) extends BlackListRequest



trait BlackListReturn 

case class CheckResult(value : Boolean) extends BlackListReturn



object  PassengerBlackListActor :

    def apply() : Behavior[BlackListRequest] = Behaviors.setup{
        context => active(Seq.empty)
    }

    private def active(blackListedPassenger : Seq[Int]) : Behavior[BlackListRequest] = Behaviors.receive{(context , message ) =>
        message match 
            case CheckPassenger(passenger, replyTo) =>
                println("check Passenger request receive ")
                replyTo ! CheckResult(blackListedPassenger.contains(passenger.id))
                Behaviors.same
            // case AddPassenger(passenger, replyTo) =>
            //     active(blackListedPassenger :+ passenger.id)

            // case RemovePassenger(passenger , replyTo) =>
            //     active(blackListedPassenger :- passenger.id)
                            

    }
