import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext

object Dispatcher :
    def apply(blackListActor : ActorRef[BlackListRequest]) : Behavior[RideRequest] = Behaviors.setup{context => new Dispatcher(context, blackListActor)}



class Dispatcher(context : ActorContext[RideRequest], blackListActor : ActorRef[BlackListRequest]) extends AbstractBehavior[RideRequest](context) : 
    override def onMessage(message : RideRequest ) : Behavior[RideRequest] =
        message match 
            case RideRequest(passenger, pickup, dropOff, actor) =>
                println("ride Request Receive")
                val dispatcherAggregator = context.spawnAnonymous(DispatcherAggregator(passenger, pickup, dropOff, actor))
                blackListActor ! CheckPassenger(passenger, dispatcherAggregator)
                Behaviors.same    
            


object DispatcherAggregator: 
    def apply(passenger : Passenger, pickup : Location , dropOff : Location , replyTo : ActorRef[RideRequestReturn] ) : Behavior[BlackListReturn] = 
        Behaviors.setup{context =>
            Behaviors.receive{(context, message ) => 
                message match 
                    case CheckResult(value) =>
                        println(s"check passenger present in the blackList : ${value}")
                        replyTo ! RideComplited("ride complited !")
                        Behaviors.stopped
            }          
        }