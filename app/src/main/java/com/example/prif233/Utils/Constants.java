package com.example.prif233.Utils;

/**
 * API Constants - Update HOME_URL with your computer's IP address!
 * 
 * To find your IP:
 * - Windows: Run 'ipconfig' in CMD, look for "IPv4 Address"
 * - Mac/Linux: Run 'ifconfig' or 'ip addr'
 * 
 * Make sure the same IP is in res/xml/network_security_config.xml
 */
public class Constants {
    
    // ============== CHANGE THIS TO YOUR IP ==============
    public static final String HOME_URL = "http://192.168.0.223:8080/";
    // ====================================================
    
    // Authentication
    public static final String VALIDATE_USER_URL = HOME_URL + "validateUser";
    public static final String HEALTH_CHECK_URL = HOME_URL + "health";
    
    // Client CRUD
    public static final String CLIENTS_URL = HOME_URL + "api/clients";
    public static final String CREATE_CLIENT_URL = CLIENTS_URL;
    public static final String GET_CLIENT_BY_ID_URL = CLIENTS_URL + "/"; // + {id}
    public static final String UPDATE_CLIENT_URL = CLIENTS_URL + "/"; // + {id}
    public static final String DELETE_CLIENT_URL = CLIENTS_URL + "/"; // + {id}
    public static final String GET_CLIENT_ORDERS_URL = CLIENTS_URL + "/"; // + {id}/orders
    
    // Driver CRUD
    public static final String DRIVERS_URL = HOME_URL + "api/drivers";
    public static final String CREATE_DRIVER_URL = DRIVERS_URL;
    public static final String GET_DRIVER_BY_ID_URL = DRIVERS_URL + "/"; // + {id}
    public static final String GET_AVAILABLE_ORDERS_URL = DRIVERS_URL + "/available-orders";
    public static final String DRIVER_PICKUP_URL = DRIVERS_URL + "/"; // + {driverId}/pickup/{orderId}
    public static final String DRIVER_DELIVER_URL = DRIVERS_URL + "/"; // + {driverId}/deliver/{orderId}
    public static final String GET_DRIVER_ORDERS_URL = DRIVERS_URL + "/"; // + {id}/orders
    
    // Restaurant
    public static final String GET_ALL_RESTAURANTS_URL = HOME_URL + "allRestaurants";
    public static final String RESTAURANTS_URL = HOME_URL + "api/restaurants";
    public static final String GET_RESTAURANT_MENU_URL = RESTAURANTS_URL + "/"; // + {id}/menu
    
    // Orders
    public static final String ORDERS_URL = HOME_URL + "api/orders";
    public static final String CREATE_ORDER_URL = ORDERS_URL;
    public static final String GET_ORDER_DETAILS_URL = ORDERS_URL + "/"; // + {id}/details
    public static final String GET_ORDERS_BY_BUYER_URL = ORDERS_URL + "/buyer/"; // + {buyerId}
    public static final String COMPLETE_ORDER_URL = ORDERS_URL + "/"; // + {id}/complete
    public static final String CANCEL_ORDER_URL = ORDERS_URL + "/"; // + {id}/cancel
    public static final String PRICING_INFO_URL = ORDERS_URL + "/pricing-info";
    
    // Chat
    public static final String CHAT_URL = HOME_URL + "api/chat";
    public static final String GET_CHAT_FOR_ORDER_URL = CHAT_URL + "/order/"; // + {orderId}
    public static final String GET_MESSAGES_FOR_ORDER_URL = CHAT_URL + "/order/"; // + {orderId}/messages
    public static final String SEND_MESSAGE_URL = CHAT_URL + "/order/"; // + {orderId}/send
    
    // Reviews
    public static final String REVIEWS_URL = HOME_URL + "api/reviews";
    public static final String REVIEW_RESTAURANT_URL = REVIEWS_URL + "/restaurant/"; // + {restaurantId}
    public static final String REVIEW_DRIVER_URL = REVIEWS_URL + "/driver/"; // + {driverId}
    public static final String GET_RATING_URL = REVIEWS_URL + "/rating/"; // + {userId}
    
    // Loyalty
    public static final String LOYALTY_URL = HOME_URL + "api/loyalty";
    public static final String GET_LOYALTY_POINTS_URL = LOYALTY_URL + "/"; // + {userId}
    public static final String LOYALTY_INFO_URL = LOYALTY_URL + "/info";
    
    // Legacy endpoints (from lecturer's template - keep for compatibility)
    public static final String CREATE_BASIC_USER_URL = HOME_URL + "insertBasic"; // Old endpoint
    public static final String GET_ORDERS_BY_USER = HOME_URL + "getOrderByUser/"; // Old endpoint
    public static final String GET_MESSAGES_BY_ORDER = HOME_URL + "getMessagesForOrder/"; // Old endpoint
    public static final String SEND_MESSAGE = HOME_URL + "sendMessage"; // Old endpoint
}
