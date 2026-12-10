import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext





trait BlackListRequest 


case class CheckPassenger(passengerId : Int , replyTo : ActorRef[BlacklistResponse] ) extends BlackListRequest
case class AddPassenger(passengerId : Int , replyTo : ActorRef[Command]) extends BlackListRequest
case class RemovePassenger(passengerId : Int, replyTo : ActorRef[Command]) extends BlackListRequest





trait BlacklistResponse

case class CheckResult(passengerId : Int, value : Boolean) extends  BlacklistResponse





object  PassengerBlackListActor :

    def apply() : Behavior[BlackListRequest] = Behaviors.setup{
        context => active(Seq.empty)
    }

    private def active(blackListedPassenger : Seq[Int]) : Behavior[BlackListRequest] = Behaviors.receive{(context , message ) =>
        message match 
            case CheckPassenger(passengerId, replyTo) =>
                context.log.info(s"checkPassenger  id : ${passengerId} receive ")
                replyTo ! CheckResult(passengerId, blackListedPassenger.contains(passengerId))
                Behaviors.same
            // case AddPassenger(passenger, replyTo) =>
            //     active(blackListedPassenger :+ passenger.id)

            // case RemovePassenger(passenger , replyTo) =>
            //     active(blackListedPassenger :- passenger.id)
                            

    }
