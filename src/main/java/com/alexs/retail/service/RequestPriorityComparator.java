package com.alexs.retail.service;

import com.alexs.retail.model.ReplenishmentRequest;

import java.util.Comparator;


// this decides who goes first when two requests are fighting 
public class RequestPriorityComparator implements Comparator<ReplenishmentRequest> {

    @Override
    public int compare(ReplenishmentRequest a, ReplenishmentRequest b) {
        // so you have to give back a number and if its minus then a goes first and if its plus then b
        // goes first and if its 0 its a draw and i kept getting this the wrong way round
        //int prio = Integer.compare(a.getPriority().getWeight(), b.getPriority().getWeight());
        // that put all the low ones at the front so b has to go first to flip it
        int prio = Integer.compare(b.getPriority().getWeight(), a.getPriority().getWeight());
        if (prio != 0) {
            return prio;
        }
        
        int byDeadline = a.getDeadline().compareTo(b.getDeadline());

        if (byDeadline !=0) {
            return byDeadline;
        }


        //
        return a.getCreatedAt().compareTo(b.getCreatedAt());
    }
}