package com.amex.identityops.utils;

public class IdentityOpsUtils {

    /**
     * Converts CPU units from cores to millicores.
     *
     * @param cores the number of cores
     * @return the equivalent value in millicores
     */
    public static int convertCoresToMillicores(double cores) {
        return (int) (cores * 1000);
    }

    /**
     * Converts memory units from gigabytes (GB) to megabytes (MB).
     *
     * @param gigabytes the amount of memory in gigabytes
     * @return the equivalent value in megabytes
     */
    public static int convertGbToMb(double gigabytes) {
        return (int) (gigabytes * 1024);
    }

    /**
     * Converts memory units from megabytes (MB) to gigabytes (GB).
     *
     * @param megabytes the amount of memory in megabytes
     * @return the equivalent value in gigabytes
     */
    public static double convertMbToGb(int megabytes) {
        return megabytes / 1024.0;
    }
}
