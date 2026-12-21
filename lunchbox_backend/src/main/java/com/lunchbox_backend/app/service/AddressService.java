package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.Address;
import com.lunchbox_backend.app.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    public List<Address> getAllAddresses() {
        return addressRepository.findAll();
    }

    public Address addAddress(Address address) {
        return addressRepository.save(address);
    }

    public Address updateAddress(String id, Address updatedAddress) {
        Address existing = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found with id: " + id));

        existing.setFullName(updatedAddress.getFullName());
        existing.setPhone(updatedAddress.getPhone());
        existing.setStreet(updatedAddress.getStreet());
        existing.setCity(updatedAddress.getCity());
        existing.setState(updatedAddress.getState());
        existing.setPincode(updatedAddress.getPincode());
        existing.setLabel(updatedAddress.getLabel());
        existing.setDefault(updatedAddress.isDefault());

        return addressRepository.save(existing);
    }

    public void deleteAddress(String id) {
        addressRepository.deleteById(id);
    }
}