package com.tms.Main.Service.impl;

import com.tms.Main.Dto.TripRequest;
import com.tms.Main.Mapper.TripMapper;
import com.tms.Main.Model.Trip;
import com.tms.Main.Repository.TripsRepository;
import com.tms.Main.Service.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TripDetailsServiceImpl implements TripDetailsService {

        private final TripsRepository tripRepository;
        private final TripMapper tripMapper;
        private final DispatchDetailsServies dispatchDetailsService;
        private final MaterialDetailsServiceImpl invoiceService;
        private final ReceiptDetailsService receiptDetailsService;
        private final EwayDetailsService ewayDetailsService;
        private final TripStatusService tripStatusService;
        private  final  TripDestinationService tripDestinationService;
        private final  BillingDetailsService billingDetailsService;
        private  final VehicleBillingService vehicleBillingService;


        public Trip createTrip(
                TripRequest request,
                Long salesVoucherId,
                Long purchaseVoucherId) {

            Trip trip = tripMapper.toEntity(request);
            trip.setSaleVoucherId(salesVoucherId);
            trip.setPurchaseVoucherId(purchaseVoucherId);
            Long partyBilling = billingDetailsService.createPartyBilling(request.getPartyBilling(),request.getCompanyId());

            if(partyBilling != null && partyBilling != 0){
                trip.setPartyBillingDetailsId(partyBilling);
            }
            Long supplierBilling =billingDetailsService.createSupplierBilling(request.getSupplierBilling(),request.getCompanyId());
            if(supplierBilling != null && supplierBilling != 0){
                trip.setSupplierBillingDetailsId(supplierBilling);
            }
            Long vehicleBillingId = vehicleBillingService.create(request.getVehicleBillingRequest()).getId();
            if(vehicleBillingId != null && vehicleBillingId != 0){
                trip.setVehicleBillingId(vehicleBillingId);
            }
            Long receiptId = receiptDetailsService.create(trip,request.getReceiptDetails());
            if(receiptId != null && receiptId != 0)
            {
                trip.setReceiptDetailsId(receiptId);
            }
            return tripRepository.save(trip);
        }

        public void createTripDetails(
                Trip trip,
                TripRequest request) {


            tripDestinationService.addDestination(trip.getTripId(),request.getToCityId());

//            receiptDetailsService.create(
//                    trip,
//                    request.getReceiptDetails()
//            );

            tripStatusService.create(
                    trip,
                    request.getUlPoint(),
                    request.getTripCompleted(),
                    request.getPodRcv(),
                    request.getPodSubmit()
            );
        }
    }
