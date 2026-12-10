import akka.actor.typed.ActorRef
import akka.actor.typed.ActorSystem
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors
import akka.actor.typed.scaladsl.AbstractBehavior
import akka.actor.typed.scaladsl.ActorContext






object Dispatcher :
    def apply(pricingService: ActorRef[PricingRequest], blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) : Behavior[RideRequest] = Behaviors.setup{context => new Dispatcher(context,pricingService, blackListActor, driverManager)}



class Dispatcher(context : ActorContext[RideRequest],pricingService : ActorRef[PricingRequest], blackListActor : ActorRef[BlackListRequest], driverManager : DriverManager) extends AbstractBehavior[RideRequest](context) : 
    override def onMessage(message : RideRequest ) : Behavior[RideRequest] =
        message match 
            case RideRequest(passenger, pickup, dropOff, replyTo) =>
                context.log.info(s"recieve request from passenger : ${passenger.id}, name : ${passenger.name}")
                context.spawnAnonymous(DispatcherAggregator(passenger,pickup, dropOff,replyTo,blackListActor,pricingService,driverManager))

                // passenger: Passenger, pickup: Location, dropOff: Location, replyTo: ActorRef[RideRequestReturn], blackListActor: ActorRef[BlackListRequest],
                //   pricingService: ActorRef[PricingRequest], driverManager: DriverManager


                // val dispatcherAggregator = context.spawnAnonymous(DispatcherAggregator(passenger, pickup, dropOff, actor, driverManager))
                // blackListActor ! CheckPassenger(passenger, dispatcherAggregator)
                Behaviors.same    
            



    