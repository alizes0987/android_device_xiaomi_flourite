#
# Copyright (C) 2024 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# Inherit from those products. Most specific first.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# Inherit some common PixelOS stuff.
$(call inherit-product, vendor/custom/config/common_full_phone.mk)
TARGET_SCREEN_WIDTH := 1280
TARGET_SCREEN_HEIGHT := 2772

# Inherit from flourite device
$(call inherit-product, device/xiaomi/flourite/device.mk)

PRODUCT_NAME := custom_flourite
PRODUCT_DEVICE := flourite
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_BRAND := Redmi
PRODUCT_MODEL := 2510ERA8BC

PRODUCT_SYSTEM_NAME := missi
PRODUCT_SYSTEM_DEVICE := flourite

PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="flourite-user 17 CP2A.260605.016 OS4.0.1.0.XPRCNXM release-keys" \
    BuildFingerprint=Redmi/flourite/flourite:17/CP2A.260605.016/OS4.0.1.0.XPRCNXM:user/release-keys \
    DeviceName=$(PRODUCT_SYSTEM_DEVICE) \
    DeviceProduct=$(PRODUCT_SYSTEM_NAME) \
    SystemDevice=$(PRODUCT_SYSTEM_DEVICE) \
    SystemName=$(PRODUCT_SYSTEM_NAME)

PRODUCT_GMS_CLIENTID_BASE := android-xiaomi
