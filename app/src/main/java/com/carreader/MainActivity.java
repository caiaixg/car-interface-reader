package com.carreader;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.widget.TextView;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * 读取车机真实接口地址
 * 适用: Android 4.2.2 (API 17) 及以下版本
 * 
 * 注意: Android 6.0+ 开始隐藏真实 MAC 地址
 *       Android 10+ 进一步限制
 *       本应用针对 Android 4.2.2 车机系统优化
 */
public class MainActivity extends Activity {

    private TextView tvInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvInfo = (TextView) findViewById(R.id.tvInfo);

        StringBuilder sb = new StringBuilder();
        sb.append("========== 车机接口地址读取 ==========\n\n");

        // ========== 1. WiFi MAC 地址 ==========
        sb.append("【WiFi 接口】\n");
        sb.append("真实 MAC 地址: ").append(getWifiMacAddress()).append("\n");
        sb.append("WiFi IP 地址:  ").append(getWifiIpAddress()).append("\n\n");

        // ========== 2. 蓝牙 MAC 地址 ==========
        sb.append("【蓝牙接口】\n");
        sb.append("蓝牙 MAC 地址: ").append(getBluetoothMac()).append("\n");
        sb.append("蓝牙状态:     ").append(getBluetoothState()).append("\n\n");

        // ========== 3. 所有网络接口 ==========
        sb.append("【所有网络接口】\n");
        sb.append(getAllNetworkInterfaces());

        sb.append("\n======================================");

        tvInfo.setText(sb.toString());
    }

    /**
     * 获取 WiFi 真实 MAC 地址
     * Android 4.2.2 可直接读取
     */
    private String getWifiMacAddress() {
        try {
            WifiManager wifi = (WifiManager) getSystemService(Context.WIFI_SERVICE);
            if (wifi != null) {
                String mac = wifi.getConnectionInfo().getMacAddress();
                if (mac != null && !mac.equals("02:00:00:00:00:00")) {
                    return mac;
                }
            }
        } catch (Exception e) {
            return "获取失败: " + e.getMessage();
        }
        // 备选方案：通过 NetworkInterface 获取
        return getMacFromNetworkInterface("wlan0");
    }

    /**
     * 获取 WiFi IP 地址
     */
    private String getWifiIpAddress() {
        try {
            WifiManager wifi = (WifiManager) getSystemService(Context.WIFI_SERVICE);
            if (wifi != null) {
                int ipInt = wifi.getConnectionInfo().getIpAddress();
                if (ipInt != 0) {
                    return intToIp(ipInt);
                }
            }
        } catch (Exception e) {
            return "获取失败: " + e.getMessage();
        }
        return "未连接";
    }

    /**
     * 获取蓝牙 MAC 地址
     * Android 4.2.2 可直接读取
     */
    private String getBluetoothMac() {
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter != null) {
                return adapter.getAddress();
            }
        } catch (SecurityException e) {
            return "权限不足: " + e.getMessage();
        }
        return "蓝牙不可用";
    }

    /**
     * 获取蓝牙状态
     */
    private String getBluetoothState() {
        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter != null) {
                if (adapter.isEnabled()) {
                    return "已开启";
                } else {
                    return "已关闭";
                }
            }
        } catch (Exception e) {
            return "获取失败";
        }
        return "蓝牙不可用";
    }

    /**
     * 通过 NetworkInterface 获取所有网络接口信息
     */
    private String getAllNetworkInterfaces() {
        StringBuilder sb = new StringBuilder();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                String name = ni.getName();
                byte[] hwAddr = ni.getHardwareAddress();
                List<InetAddress> addresses = Collections.list(ni.getInetAddresses());

                sb.append("接口: ").append(name).append("\n");
                sb.append("  MAC: ").append(hwAddr != null ? bytesToMac(hwAddr) : "N/A").append("\n");

                for (InetAddress addr : addresses) {
                    if (!addr.isLoopbackAddress()) {
                        sb.append("  IP:  ").append(addr.getHostAddress()).append("\n");
                    }
                }
                sb.append("\n");
            }
        } catch (Exception e) {
            sb.append("获取网络接口失败: ").append(e.getMessage());
        }
        return sb.toString();
    }

    /**
     * 从 NetworkInterface 按名称获取 MAC
     */
    private String getMacFromNetworkInterface(String interfaceName) {
        try {
            NetworkInterface ni = NetworkInterface.getByName(interfaceName);
            if (ni != null) {
                byte[] mac = ni.getHardwareAddress();
                if (mac != null) {
                    return bytesToMac(mac);
                }
            }
        } catch (Exception e) {
            // ignore
        }
        return "未找到";
    }

    private String bytesToMac(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) sb.append(":");
            sb.append(String.format("%02x", bytes[i] & 0xff));
        }
        return sb.toString();
    }

    private String intToIp(int ip) {
        return String.format("%d.%d.%d.%d",
                (ip & 0xff),
                (ip >> 8 & 0xff),
                (ip >> 16 & 0xff),
                (ip >> 24 & 0xff));
    }
}
