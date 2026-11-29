package com.sabeer.database.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        int module = args.length == 0 ? 1 : Integer.parseInt(args[0]);
        try (SessionFactory factory = HibernateConfig.createSessionFactory()) {
            switch (module) {
                case 1 -> crud(factory);
                case 2 -> lifecycle(factory);
                case 3 -> flushAndRollback(factory);
                default -> throw new IllegalArgumentException("Choose module 1, 2, or 3.");
            }
        }
    }

    private static void crud(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking booking = new Booking("Hibernate Demo", new BigDecimal("125.00"));
            session.persist(booking);
            tx.commit();
            Long id = booking.getId();
            System.out.println("Inserted booking: " + id);

            Transaction readTx = session.beginTransaction();
            Booking found = session.find(Booking.class, id);
            System.out.println("Found: " + found.getCustomerName() + " / " + found.getAmount());
            found.setAmount(new BigDecimal("150.00")); // managed update: dirty checking
            readTx.commit();

            Transaction deleteTx = session.beginTransaction();
            session.remove(found);
            deleteTx.commit();
            System.out.println("Deleted demo booking: " + id);
        }
    }

    private static void lifecycle(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking first = session.find(Booking.class, 1L);
            Booking second = session.find(Booking.class, 1L);
            System.out.println("Same managed instance? " + (first == second));

            session.detach(first);
            first.setAmount(new BigDecimal("333.00")); // detached: not tracked
            Booking managedCopy = (Booking) session.merge(first); // state is copied
            System.out.println("merge returned same object? " + (first == managedCopy));
            tx.commit();
        }
    }

    private static void flushAndRollback(SessionFactory factory) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            Booking booking = session.find(Booking.class, 1L);
            BigDecimal original = booking.getAmount();
            booking.setAmount(original.add(new BigDecimal("10.00")));
            session.flush(); // SQL executes, but transaction is still open
            tx.rollback(); // the flushed update is rolled back
            System.out.println("Rolled back flushed change for booking 1");
        }
    }
}