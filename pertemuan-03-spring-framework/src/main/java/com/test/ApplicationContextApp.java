package com.test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import com.test.model.Department;
import com.test.model.Employee;
import com.test.model.Mahasiswa;

@SpringBootApplication
public class ApplicationContextApp {
    public static void main(String[] args) {
        SpringApplication.run(ApplicationContextApp.class, args);
        try (ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("spring.xml")) {
            Mahasiswa mahasiswa = context.getBean("mahasiswa", Mahasiswa.class);
            System.out.println("Nama     : " + mahasiswa.getNama());
            System.out.println("NIM      : " + mahasiswa.getNim());
            System.out.println("Hobi     : " + mahasiswa.getHobi());
            System.out.println("Tanggal  : " + mahasiswa.getTanggal());
            System.out.println("\n");

            Employee employee = context.getBean("employee", Employee.class);
            System.out.println("Divisi     : " + employee.getDivisi());
            System.out.println("Nama      : " + employee.getNama());
            System.out.println("Nik     : " + employee.getNik());
            System.out.println("Sub Divisi  : " + employee.getSubDivisi());
            System.out.println("\n");

            Department department = context.getBean("department", Department.class);
            System.out.println("Department     : " + department.getNamaDepartment());
            System.out.println("Kode Gedung    : " + department.getKodeGedung());
        }
    }
}
