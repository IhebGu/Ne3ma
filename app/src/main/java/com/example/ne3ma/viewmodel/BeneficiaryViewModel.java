package com.example.ne3ma.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.repository.Ne3maRepository;

import java.util.List;

/**
 * ViewModel for beneficiary-related operations.
 */
public class BeneficiaryViewModel extends AndroidViewModel {

    private final Ne3maRepository repository;
    private final MutableLiveData<Order> currentOrder = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public BeneficiaryViewModel(@NonNull Application application) {
        super(application);
        repository = new Ne3maRepository(application);
    }

    /**
     * Get orders for a beneficiary.
     */
    public LiveData<List<Order>> getOrdersForBeneficiary(long beneficiaryId) {
        return repository.getOrdersByBeneficiaryLive(beneficiaryId);
    }

    /**
     * Get current order LiveData.
     */
    public LiveData<Order> getCurrentOrder() {
        return currentOrder;
    }

    /**
     * Get loading state.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Load order by ID.
     */
    public void loadOrder(long orderId) {
        isLoading.setValue(true);
        repository.getOrderById(orderId, order -> {
            currentOrder.postValue(order);
            isLoading.postValue(false);
        });
    }

    /**
     * Get order LiveData by ID.
     */
    public LiveData<Order> getOrderLive(long orderId) {
        return repository.getOrderByIdLive(orderId);
    }

    /**
     * Load user info for displaying family size and priority.
     */
    public void loadUserInfo(long userId, OnUserLoadedListener listener) {
        repository.getUserById(userId, user -> {
            if (listener != null) {
                listener.onUserLoaded(user);
            }
        });
    }

    public interface OnUserLoadedListener {
        void onUserLoaded(User user);
    }
}

