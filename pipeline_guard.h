#pragma once
#include <string>
#include <fstream>
#include <sys/file.h>
#include <fcntl.h>
#include <unistd.h>
#include <mutex>
namespace ufe3 { class PipelineGuard {std::string dir;int fd=-1;std::mutex m;public:explicit PipelineGuard(std::string d):dir(std::move(d)){}void init(){std::string lock=dir+"/pipelines-guard.lock";fd=open(lock.c_str(),O_CREAT|O_RDWR,0600);if(fd>=0)flock(fd,LOCK_EX);std::ifstream building(dir+"/pipelines-building.txt");std::ofstream deny(dir+"/pipelines.txt",std::ios::app);std::string line;while(std::getline(building,line))if(!line.empty())deny<<line<<"\n";building.close();std::ofstream(dir+"/pipelines-building.txt",std::ios::trunc);if(fd>=0){flock(fd,LOCK_UN);close(fd);fd=-1;}}int count(){std::ifstream f(dir+"/pipelines.txt");int n=0;std::string s;while(std::getline(f,s))if(!s.empty())++n;return n;}}; }
