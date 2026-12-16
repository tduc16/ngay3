package com.ngay3.Ngay3.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@NotBlank(message = "Tên không được để trống")
	private String name;

	@NotNull(message = "Tuổi không được để trống")
	@Positive(message = "Tuổi phải lớn hơn 0")
	private Integer age;

	private String address;
	private String phone;

	@NotBlank(message = "Email không được để trống")
	private String email;
	public User() {
	}
	public User(Long id, String name, Integer age, String address, String phone, String email) {
		this.id = id;
		this.name = name;
		this.age = age;
		this.address = address;
		this.phone = phone;
		this.email = email;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public Integer getAge() {
		return age;
	}
	public void setAge(Integer age) {
		this.age = age;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public static List<User> sampleUsers() {
		List<User> users = new ArrayList<>();
		users.add(new User(null, "Nguyen Van An", 22, "Ha Noi", "0901111111", "an@gmail.com"));
		users.add(new User(null, "Tran Thi Binh", 25, "Da Nang", "0902222222", "binh@gmail.com"));
		users.add(new User(null, "Le Van Cuong", 30, "Ho Chi Minh", "0903333333", "cuong@gmail.com"));
		users.add(new User(null, "Pham Thi Dung", 19, "Hai Phong", "0904444444", "dung@gmail.com"));
		return users;
	}
}
