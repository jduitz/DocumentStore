# Document Store & Search Engine

## Overview

This project implements a **document storage and search engine** in Java. It was developed as a semester-long project for a Data Structures course and incrementally builds a fully functional system using multiple classic data structures.

The final stage implements a **two-tier storage system (RAM + disk)** that efficiently manages documents, supports advanced search capabilities, and enforces memory limits.

## Features

- Store documents using a **URI identifier**
- Support **text and binary documents**
- **Keyword and prefix search** using a Trie
- **Undo operations** for document modifications
- **Memory management** with least-recently-used eviction
- **Two-tier storage** where documents automatically move between RAM and disk

## Data Structures Implemented

This project required implementing several data structures from scratch and integrating them into a working system:

- **Hash Table** – used in earlier stages of the project  
- **Stack** – supports undo operations  
- **Trie** – enables efficient keyword and prefix search  
- **Min Heap** – tracks document usage for LRU eviction  
- **B-Tree** – primary storage structure for documents  

## Two-Tier Storage System

The final system stores documents in memory until memory limits are reached. When limits are exceeded:

1. The **least recently used document** is identified using a MinHeap.
2. The document is **serialized to disk** as JSON.
3. The B-Tree retains the key while the value becomes `null`, indicating the document is stored on disk.
4. If the document is requested again, it is **automatically deserialized and restored to memory**.

## Technologies

- Java
- Maven
- JUnit
- Gson (for document serialization)

## Author

Jack Duitz