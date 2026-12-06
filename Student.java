package com.devisri.sms;

/** One row of the students table. */
public record Student(int id, String rollNo, String name, String email,
                      String department, int year, String phone) {
}
