package com.zekumoru.library.model.service;

import java.util.List;

import com.zekumoru.library.model.dao.BookDao;
import com.zekumoru.library.model.dto.CreateBookDto;
import com.zekumoru.library.model.dto.UpdateBookDto;
import com.zekumoru.library.model.po.Book;

public class BookService {
	private final BookDao dao = new BookDao();
	
	public Book getById(int id) {
		return dao.findById(id);
	}
	
	public List<Book> getByPage(int page, int size) {
		return dao.findPage(page, size);
	}
	
	public int countAll() {
		return dao.countAll();
	}
	
	public Book create(CreateBookDto dto) {
		return dao.insertOne(dto.getTitle(), dto.getAuthor());
	}
	
	public Book update(int id, UpdateBookDto dto) {
		return dao.updateOne(id, dto.getTitle(), dto.getAuthor());
	}
	
	public boolean delete(int id) {
		return dao.deleteOne(id);
	}
}
