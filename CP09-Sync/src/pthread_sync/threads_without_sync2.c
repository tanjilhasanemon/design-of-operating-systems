#include <pthread.h> 
#include <stdio.h> 
#include <stdlib.h> 
#include <string.h> 
#include <unistd.h> 
  
pthread_t tid[2]; 
int counter=0; 
  
void* trythis() 
{ 
    unsigned long i = 0; 
    
    //printf("\n Job %d has started i = %u\n", counter,i); 
  
    for (i = 0; i < (0xFFFFFFF); i++) 
        counter += 1;  
    //printf("\n Counter = %u \n", counter); 
  
    return NULL; 
} 
  
int main(void) 
{ 
    int i = 0; 
    int error; 
  
    while (i < 2) { 
        error = pthread_create(&(tid[i]), NULL, &trythis, NULL); 
        if (error != 0) 
            printf("\nThread can't be created : [%s]", strerror(error)); 
        i++; 
    } 
  
    pthread_join(tid[0], NULL); 
    pthread_join(tid[1], NULL); 
	printf("\n Counter = %u \n", counter);
  
    return 0; 
}