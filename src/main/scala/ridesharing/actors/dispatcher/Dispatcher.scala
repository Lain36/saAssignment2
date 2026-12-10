import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext


trait ResultFragment 

case class CheckResult(value : Boolean) extends ResultFragment
case class RideOfferResult(value : Boolean) extends ResultFragment





object Dispatcher :
    def apply(blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) : Behavior[RideRequest] = Behaviors.setup{context => new Dispatcher(context, blackListActor, driverManager)}



class Dispatcher(context : ActorContext[RideRequest], blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) extends AbstractBehavior[RideRequest](context) : 
    override def onMessage(message : RideRequest ) : Behavior[RideRequest] =
        message match 
            case RideRequest(passenger, pickup, dropOff, actor) =>
                println("ride Request Receive")


                // passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[RideRequestReturn], blackListActor: ActorRef[BlackListRequest],
                //   pricingService: ActorRef[PricingRequest], driverManager: DriverManager


                val dispatcherAggregator = context.spawnAnonymous(DispatcherAggregator(passenger, pickup, dropOff, actor, driverManager))
                blackListActor ! CheckPassenger(passenger, dispatcherAggregator)
                Behaviors.same    
            


object DispatcherAggregator: 
    def apply(passenger : Passenger, pickup : Location , dropOff : Location , replyTo : ActorRef[RideRequestReturn], driverManager : DriverManager ) : Behavior[ResultFragment] = 
        Behaviors.setup{context =>
            Behaviors.receive{(context, message ) => 
                message match 
                    case CheckResult(value) =>
                        println(s"check whether or not passenger present in the blackList : ${value}")

                        var driver : Option[RegisteredDriver] = driverManager.findClosestDriver(pickup)
                        // driver match 
                        //     case Some(dr) =>
                        //         println(s"driver found : name ${dr.name}, id : ${dr.id} ")

                        replyTo ! RideComplited("ride complited !")
                        Behaviors.stopped
            }          
        }

    