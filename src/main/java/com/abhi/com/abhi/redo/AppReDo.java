package com.abhi.com.abhi.redo;

import com.abhi.exception.OrderNotFoundException;
import com.abhi.model.Order;
import com.abhi.model.Status;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;


import static com.abhi.model.Status.*;


public class AppReDo {

    public static Predicate<Order> invalidAmountFilter = order -> order.getAmount() >0;
    public static Predicate<Order> pendingFilter = order -> order.getStatus().equals(PENDING);
    public static Predicate<Order> cancelledFilter = order -> order.getStatus().equals(CANCELLED);
    public static double thresHold = 72.0;
    public static Predicate<Order> thresHoldFilter = order -> order.getAmount() > thresHold;

    public static void main(String[] args) {

        List<Order> orders = List.of(
                new Order(1,PENDING,56.0),
                new Order(2,PENDING,89),
                new Order(3,PENDING,42.0),

                new Order(4,SHIPPED,78.0),
                new Order(5,SHIPPED,61.0),
                new Order(6,SHIPPED,42.0),

                new Order(7,CANCELLED,55.0),
                new Order(8,CANCELLED,46.0),
                new Order(9,CANCELLED,36.0),
                new Order(10,CANCELLED,6.0)

        );

        System.out.println(totalAmountByStatus(orders));
        System.out.println(orderIdsByStatus(orders));
        System.out.println(countByStatus(orders));
        System.out.println(averageAmountByStatus(orders));
        System.out.println(splitByThreshold(orders));
        System.out.println(orderIdsAsString(orders));
        System.out.println(totalsInEnumOrder(orders));


        //Part B
        System.out.println(totalUsingReduce(orders));
        System.out.println(pendingAboveThreshold(orders));
        System.out.println(notCancelled(orders));
        System.out.println(hasPendingAbove(orders));
        System.out.println(topNByAmount(orders,2));
        System.out.println(sortByStatusThenAmountDesc(orders));
        System.out.println(highestOrder(orders));

        //Part C
        System.out.println(findById(orders,5));
        System.out.println(amountOrDefault(orders,78, 89.0));
        System.out.println(findOrderExpensive(orders,5));
        System.out.println(findOrderLessExpensive(orders,5));
        System.out.println(statusName(orders,5));
        try{
            System.out.println(orderOrThrow(orders,78));
        }catch (RuntimeException e){
            System.out.println(e.getMessage());
        }

        //isPresent() + get() is bad because you are doing double operation for getting value instead using orelse get is short and safe
        //there is no point of using optional as method parameter as you will have to everytime flatten it to use it
        //Optional is container where we can check if it has a value and then perform operation collection is already a container

        //Part D
        try{
            List<Integer> orderList = Arrays.asList(5,6,8,9);
            orderList.set(1,89);
            System.out.println(orderList);
            orderList.add(89);
        }catch (RuntimeException r){
            System.out.println("It is backed by fixed size array so wont be allowed but in array element can be set");
        }

        try{
            List<Integer> orderList1  = List.of(2,4,5,6);
            orderList1.add(56);
        }catch (RuntimeException r){
            System.out.println("not allowed to add in immutable list");
        }

        try{
            List<String> orderList2 = List.of("hello", null);
        }catch (RuntimeException r){
            System.out.println("Exception while adding different types");
        }


        List<Integer> orginalList = new ArrayList<>();
        orginalList.add(5);
        orginalList.add(6);
        List<Integer> unmodifiableList = Collections.unmodifiableList(orginalList);
        List<Integer> copyList = List.copyOf(orginalList);
        System.out.println(unmodifiableList);
        System.out.println(copyList);
        orginalList.add(7);
        System.out.println(unmodifiableList);
        System.out.println(copyList);

        System.out.println(new BigDecimal(0.1));
        System.out.println(BigDecimal.valueOf(0.1));
        System.out.println(new BigDecimal("0.1"));
        System.out.println(0.1+0.2);

    }

    public static Map<Status, Double> totalAmountByStatus(List<Order> orders) {
       return orders.stream().filter(invalidAmountFilter).collect(Collectors.groupingBy(Order::getStatus,Collectors.summingDouble(Order::getAmount)));
    }

    public static Map<Status, List<Long>> orderIdsByStatus(List<Order> orders){
        return orders.stream().collect(Collectors.groupingBy(Order::getStatus,Collectors.mapping(Order::getOrderId,Collectors.toList())));
    }

    public static Map<Status, Long> countByStatus(List<Order> orders){
        return orders.stream().collect(Collectors.groupingBy(Order::getStatus,Collectors.mapping(Order::getOrderId,Collectors.counting())));
    }

    public static Map<Status, Double> averageAmountByStatus(List<Order> orders){
        return orders.stream().collect(Collectors.groupingBy(Order::getStatus,Collectors.averagingDouble(Order::getAmount)));
    }

    public static Map<Boolean, List<Order>> splitByThreshold(List<Order> orders){
        return orders.stream().collect(Collectors.partitioningBy(thresHoldFilter));
    }

    public static String orderIdsAsString(List<Order> orders){
        return orders.stream().map(order -> String.valueOf(order.getOrderId())).collect(Collectors.joining(","));
    }

    public static Map<Status, Double> totalsInEnumOrder(List<Order> orders){
        return orders.stream().collect(Collectors.groupingBy(Order::getStatus,TreeMap::new,Collectors.summingDouble(Order::getAmount)));
    }

    public static double totalUsingReduce(List<Order> orders){
        return orders.stream().map(Order::getAmount).reduce(0.0,Double::sum);
    }

    public static List<Order> pendingAboveThreshold(List<Order> orders){
        return orders.stream().filter(pendingFilter.and(thresHoldFilter)).toList();
    }

    public static List<Order> notCancelled(List<Order> orders){
        return orders.stream().filter(cancelledFilter.negate()).toList();
    }

//filter will run for everything then count and then it will say if is having more than one
    public static boolean hasPendingAbove(List<Order> orders){
        return orders.stream().anyMatch(pendingFilter.and(thresHoldFilter));
    }

    public static List<Order> topNByAmount(List<Order> orders, int n){
       return orders.stream().sorted(Comparator.comparing(Order::getAmount).reversed()).limit(n).toList();
    }

    public static List<Order> sortByStatusThenAmountDesc(List<Order> orders){
        return orders.stream().sorted(Comparator.comparing(Order::getStatus).thenComparing(Comparator.comparing(Order::getAmount).reversed())).toList();
    }

    public static Optional<Order> highestOrder(List<Order> orders){
        return orders.stream().sorted(Comparator.comparing(Order::getOrderId).reversed()).findFirst();
    }

    public static Optional<Order> findById(List<Order> orders, long id){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst();

    }

    public static double amountOrDefault(List<Order> orders, long id, double defaultValue){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst().map(Order::getAmount).orElse(defaultValue);
    }



    public static Order findOrderExpensive(List<Order> orders, long id){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst().orElse(computeExpensive());
    }

    public static Order findOrderLessExpensive(List<Order> orders, long id){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst().orElseGet(()->computeExpensive());
    }

    private static Order computeExpensive(){
        System.out.println("Expensive DB Operation");
        return new Order(47,PENDING,89.0);
    }

    public static Order orderOrThrow(List<Order> orders, long id){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst().orElseThrow(()-> new OrderNotFoundException(("Order %d not found.".formatted(id))));
    }

    public static String statusName(List<Order> orders, long id){
        return orders.stream().filter(order -> order.getOrderId() == id).findFirst().map(Order::getStatus).get().name();
    }


}
