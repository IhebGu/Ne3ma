package com.example.ne3ma.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ne3ma.data.model.Donation;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.repository.Ne3maRepository;
import com.example.ne3ma.utils.DonationUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for donor-related operations.
 */
public class DonorViewModel extends AndroidViewModel {

    private final Ne3maRepository repository;
    private final MutableLiveData<String> impactMessage = new MutableLiveData<>();
    private final MutableLiveData<DonationResult> donationResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public DonorViewModel(@NonNull Application application) {
        super(application);
        repository = new Ne3maRepository(application);
    }

    /**
     * Calculate and update impact message based on quantity.
     */
    public void calculateImpact(int quantity) {
        String message = DonationUtil.getImpactMessage(quantity);
        impactMessage.setValue(message);
    }

    /**
     * Get impact message LiveData.
     */
    public LiveData<String> getImpactMessage() {
        return impactMessage;
    }

    /**
     * Get donation result LiveData.
     */
    public LiveData<DonationResult> getDonationResult() {
        return donationResult;
    }

    /**
     * Get loading state.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Get donations by donor.
     */
    public LiveData<List<Donation>> getDonationsByDonor(long donorId) {
        return repository.getDonationsByDonorLive(donorId);
    }

    /**
     * Calculate food distribution among families based on their size and priority.
     * Families with higher priority get served first.
     * Each family receives food proportional to their family size.
     */
    public void calculateFoodDistribution(int totalQuantity, OnDistributionCalculatedListener listener) {
        repository.getAllBeneficiariesByPriority(beneficiaries -> {
            List<FamilyAllocation> distribution = new ArrayList<>();
            int remainingQuantity = totalQuantity;

            // Distribute food to families by priority order
            for (User beneficiary : beneficiaries) {
                if (remainingQuantity <= 0) break;

                int familySize = beneficiary.getFamilySize();
                // Allocate minimum of family size or remaining quantity
                int allocation = Math.min(familySize, remainingQuantity);

                if (allocation > 0) {
                    FamilyAllocation familyAlloc = new FamilyAllocation();
                    familyAlloc.beneficiaryId = beneficiary.getId();
                    familyAlloc.familyName = beneficiary.getName();
                    familyAlloc.familySize = familySize;
                    familyAlloc.priority = beneficiary.getPriority();
                    familyAlloc.allocatedQuantity = allocation;
                    distribution.add(familyAlloc);

                    remainingQuantity -= allocation;
                }
            }

            if (listener != null) {
                listener.onDistributionCalculated(distribution);
            }
        });
    }

    /**
     * Calculate total points for all deliveries from donor location.
     */
    public void calculateTotalPointsForDeliveries(double donorLat, double donorLon, OnTotalPointsCalculatedListener listener) {
        repository.calculateTotalDeliveryPoints(donorLat, donorLon, (totalPoints, totalDistance) -> {
            if (listener != null) {
                listener.onTotalPointsCalculated(totalPoints, totalDistance);
            }
        });
    }

    /**
     * Create a new donation with automatic distribution to multiple families.
     */
    public void createDonation(Donation donation) {
        isLoading.setValue(true);

        repository.createDonationWithMultipleOrders(donation, (donationId, orderCount, totalPoints) -> {
            DonationResult result = new DonationResult();
            result.donationId = donationId;
            result.orderCount = orderCount;
            result.rewardPoints = totalPoints;
            result.success = donationId > 0 && orderCount > 0;

            // Post to main thread
            donationResult.postValue(result);
            isLoading.postValue(false);
        });
    }

    /**
     * Find nearest beneficiary for a location.
     */
    public void findNearestBeneficiary(double lat, double lon, OnBeneficiaryFoundListener listener) {
        repository.findNearestBeneficiary(lat, lon, (beneficiary, distanceKm) -> {
            if (listener != null) {
                listener.onBeneficiaryFound(beneficiary, distanceKm);
            }
        });
    }

    /**
     * Result class for donation creation.
     */
    public static class DonationResult {
        public long donationId;
        public long orderId;
        public int orderCount;
        public double distanceKm;
        public int rewardPoints;
        public boolean success;
    }

    /**
     * Allocation for a single family.
     */
    public static class FamilyAllocation {
        public long beneficiaryId;
        public String familyName;
        public int familySize;
        public int priority;
        public int allocatedQuantity;
    }

    /**
     * Callback for beneficiary lookup.
     */
    public interface OnBeneficiaryFoundListener {
        void onBeneficiaryFound(User beneficiary, double distanceKm);
    }

    /**
     * Callback for distribution calculation.
     */
    public interface OnDistributionCalculatedListener {
        void onDistributionCalculated(List<FamilyAllocation> distribution);
    }

    /**
     * Callback for total points calculation.
     */
    public interface OnTotalPointsCalculatedListener {
        void onTotalPointsCalculated(int totalPoints, double totalDistance);
    }
}

