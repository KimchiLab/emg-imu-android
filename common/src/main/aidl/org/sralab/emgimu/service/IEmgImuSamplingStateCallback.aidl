package org.sralab.emgimu.service;

oneway interface IEmgImuSamplingStateCallback {
    void handleData(in BluetoothDevice device, in boolean state);
}