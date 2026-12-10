

sealed trait PricingResponse

case class FareCalculated( amount: Float) extends PricingResponse
case class FareCalculationFailed(reason: String) extends PricingResponse


case class CalculateFare(pickup : Location , dropOff : Location , replyTo : ActorRef[Command])



object PricingService: 
    def apply() : Behavior[CalculateFare] : Behaviors.onMessage{
        case CalculateFare(pickup, dropOff, replyTo) =>
            println("pricing service receive calculateFare")
            replyTo ! FareCalculated(12.15)
            Behaviors.same
    }
