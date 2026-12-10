

import akka.actor.typed.ActorRef
import akka.actor.typed.Behavior
import akka.actor.typed.scaladsl.Behaviors


sealed trait PricingResponse

case class FareCalculated( amount: Float) extends PricingResponse
case class FareCalculationFailed(reason: String) extends PricingResponse


trait PricingRequest 

// case class PricingRequest(pickup : Location , dropOff : Location , replyTo : ActorRef[PricingResponse])

case class CalculateFare(pickup : Location , dropOff : Location , replyTo : ActorRef[PricingResponse]) extends  PricingRequest


object PricingService: 
    def apply() : Behavior[PricingRequest]  = Behaviors.receiveMessage{
        case CalculateFare(pickup, dropOff, replyTo) =>
            // context.log.info(s"pricing service receive calculateFare pickup : ${pickup}")
            replyTo ! FareCalculated(12.15)
            Behaviors.same
    }
